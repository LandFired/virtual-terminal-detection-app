# MyApplication2

## 项目结构

```text
MyApplication2/
├─ README.md                             // 本说明
├─ settings.gradle.kts                   
├─ build.gradle.kts                      
├─ gradle.properties                     
├─ local.properties                      ! 本机路径配置（SDK 路径等），不要提交
├─ gradlew.bat                           
├─ .gitignore                            
├─ .gradle/                              ! Gradle 缓存（自动生成，不要提交）
├─ gradle/
│  ├─ libs.versions.toml                 
│  └─ wrapper/
│     ├─ gradle-wrapper.properties       
│     └─ gradle-wrapper.jar              
├─ openapi                               // 接口定义，复制到服务器端
└─ app/                                  // 应用模块
   ├─ build.gradle.kts                   
   ├─ proguard-rules.pro                 
   ├─ .gitignore                         
   ├─ build/                             ! 构建输出（自动生成，不要提交）
   └─ src/
      ├─ main/
      │  ├─ AndroidManifest.xml          // 应用清单（权限、Activity 声明等）
      │  ├─ java/com/example/myapplication/
      │  │  ├─ MainActivity.java         // 主界面与测试流程编排、网络交互、UI 逻辑
      │  │  ├─ CPUBench.java             // CPU 压测/任务序列执行逻辑
      │  │  ├─ CPUMonitor.java           // CPU 使用率监控
      │  │  ├─ MagnetometerMonitor.java  // 磁力计采集、采样率计算、CSV 输出
      │  │  ├─ VibrationBench.java       // 振动测试流程控制
      │  │  └─ VibrationMonitor.java     // 加速度采集、采样率计算、数据列表/导出
      │  ├─ res/                         // 资源目录（layout/values/xml/mipmap 等））
      ├─ androidTest/                    
      └─ test/                           
```

---

## 测试流程（与当前代码一致）

用户点击开始 → 读取重复次数（硬编码） → 获取服务器配置（磁/振） →
并行启动两种测试（磁+CPU / 振动+加速度）→ 数据采集并落盘 CSV →
两路各自完成后上传 CSV → 两路都上传完成后判断是否继续下一轮 →
全部轮次完成后轮询服务器认证结果（processing/设备型号）

备注：

- 图表下载功能在代码中存在，但当前默认未在“测试完成”路径自动调用（被注释）。
- UI 中“配置/状态/图表”等区域当前在布局里设为隐藏，但控件仍存在且会被代码读写。

---

## 函数调用关系详解

“函数调用关系”写法必须是：自然语言说明 + 在句末用括号标注函数名
只写作者自定义函数的调用链，不包含库函数/框架函数。


---

## 主链路：一次（或多次）组合测试

- 用户点击“开始测试”，读取重复次数并进入自动拉取配置（startTest）
   - 并行触发磁与振两类配置拉取（fetchConfigFromServerForTest）
      - 拉取磁配置并把 JSON 写回输入框（fetchMagneticConfigFromServerForTest）
         - 将服务端 JSON 数组转为逗号字符串（convertJsonArrayToString）
         - 标记磁配置已就绪并尝试开始测试（checkConfigFetchedAndStartTest）
      - 拉取振配置并把 JSON 写回输入框（fetchVibrationConfigFromServerForTest）
         - 将服务端 JSON 数组转为逗号字符串（convertJsonArrayToString）
         - 标记振配置已就绪并尝试开始测试（checkConfigFetchedAndStartTest）
   - 当磁/振配置都就绪后，重置完成标记并启动单次组合测试（startSingleCombinedTest）
      - 清空上一次振动数据采集状态（clearData）
      - 读取输入框参数并启动磁力计采集 + CPU 压测（startMagneticTestWithLocalParams）
         - 从输入框解析磁测试参数（getMagneticTestParams）
            - 将逗号分隔文本解析为整数列表（parseCommaSeparatedString）
         - 开始磁力计录制并创建 CSV 文件（startRecording）
         - 按 CPU 核数启动压测线程并执行任务序列（startTest）
      - 读取输入框参数并启动振动序列 + 加速度采集（startVibrationTestWithLocalParams）
         - 从输入框解析振动序列数组（getVibrationTestParams）
            - 将逗号分隔文本解析为整数数组（parseCommaSeparatedStringToArray）
         - 开始加速度录制并创建 CSV 文件（startRecording）
         - 把测试轮次写入采集器记录字段（setTestRound）
         - 执行振动序列并在每个周期更新振动状态（startTest）

---

## 磁测试完成 → 上传 → 汇合

- CPU 压测结束后触发“磁测试完成回调”，停止磁力计并进入上传流程（onMagneticTestFinished）
   - 停止磁力计录制并关闭 CSV（stopRecording）
   - 读取 CSV 文件并组装上传字段（uploadMagneticSensorData）
      - 获取磁 CSV 文件句柄（getOutputCsvFile）
      - 拼接设备信息字符串用于上传（getDeviceInfo）
      - 读取磁采样率（getAverageSamplingRate）
   - 无论上传成功/失败，标记磁侧完成并尝试进入汇合处理（handleTestCompletion）

---

## 振测试完成 → 上传 → 汇合

- 振动序列执行结束后触发“振测试完成回调”，停止加速度并进入上传流程（onVibrationTestFinished）
   - 停止加速度录制并关闭 CSV（stopRecording）
   - 读取 CSV 文件并组装上传字段（saveVibrationDataToCSVAndUpload）
      - 获取振 CSV 文件句柄（getOutputCsvFile）
      - 拼接设备信息字符串用于上传（getDeviceInfo）
      - 读取振采样率（getAverageSamplingRate）
   - 无论上传成功/失败，标记振侧完成并尝试进入汇合处理（handleTestCompletion）

---

## 汇合后：连续测试 or 认证轮询

- 当磁/振两侧都标记完成后，增加已完成次数并决定是否开始下一轮（handleTestCompletion）
   - 累加已完成测试次数（incrementTestCount）
   - 判断是否需要继续连续测试（shouldContinueTesting）
      - 若需要继续，则延迟后再次启动单次组合测试（startSingleCombinedTest）
      - 若不需要继续，则进入虚拟机验证轮询（requestVMVerification）
         - 解析服务器返回的最终设备型号并写入日志（handleVerificationResult）

---

## 停止流程

- 用户点击“停止测试”，停止两路采集与执行并退出连续模式（stopCombinedTest）
   - 停止磁力计录制（stopRecording）
   - 停止 CPU 压测（stopTest）
   - 停止振动序列（stopTest）

---

