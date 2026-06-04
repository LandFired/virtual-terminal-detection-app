package com.example.myapplication;

// ================== Android核心包导入 ==================
import android.annotation.SuppressLint;              // 抑制Lint警告注解
import android.content.Context;                     // 应用上下文
import android.hardware.Sensor;                     // 传感器硬件接口
import android.hardware.SensorEvent;                // 传感器事件数据
import android.hardware.SensorEventListener;        // 传感器事件监听器接口
import android.hardware.SensorManager;              // 传感器管理器
import android.Manifest;                            // 权限声明常量
import android.content.pm.PackageManager;           // 包管理器
import android.os.Bundle;                           // Activity状态保存包
import android.os.Handler;                          // 主线程处理器
import android.os.Looper;                           // 消息循环器
import android.os.Vibrator;                         // 振动器服务
import android.util.Log;                            // 日志工具
import android.view.View;                           // 视图基类
import android.widget.Button;                       // 按钮控件
import android.widget.TextView;                     // 文本视图控件
import androidx.appcompat.app.AppCompatActivity;    // 兼容性Activity基类
import androidx.core.app.ActivityCompat;            // 兼容性Activity工具
import androidx.core.content.ContextCompat;         // 兼容性上下文工具
import android.os.Environment;                      // 外部存储环境
import android.os.Build;                            // 系统版本信息
import android.os.VibrationEffect;                  // 振动效果（API 26+）
import android.graphics.Bitmap;                     // 位图类
import android.graphics.BitmapFactory;              // 位图工厂
import android.widget.ImageView;                    // 图像视图控件
import android.widget.EditText;                     // 编辑文本控件
import android.widget.ProgressBar;                  // 进度条控件

// ================== Java IO和网络包导入 ==================
import java.io.BufferedWriter;                      // 缓冲写入器
import java.io.File;                                // 文件类
import java.io.FileWriter;                          // 文件写入器
import java.io.IOException;                         // IO异常
import java.io.InputStream;                         // 输入流
import java.io.OutputStream;                        // 输出流
import java.io.FileInputStream;                     // 文件输入流
import java.io.FileOutputStream;                    // 文件输出流
import java.io.DataOutputStream;                    // 数据输出流
import java.io.BufferedReader;                      // 缓冲读取器
import java.io.InputStreamReader;                   // 输入流读取器
import java.net.HttpURLConnection;                  // HTTP连接
import java.net.URL;                                // URL类
import java.net.URLEncoder;                         // URL编码器

// ================== Java工具包导入 ==================
import java.text.SimpleDateFormat;                  // 简单日期格式化器
import java.util.Date;                              // 日期类
import java.util.ArrayList;                         // 动态数组列表
import java.util.List;                              // 列表接口
import java.util.Locale;                            // 本地化设置
import java.util.Collections;                       // 集合工具类
import java.util.concurrent.CopyOnWriteArrayList;   // 线程安全的写时复制列表

// ================== JSON处理包导入 ==================
import org.json.JSONArray;                          // JSON数组
import org.json.JSONObject;                         // JSON对象
import org.json.JSONException;                      // JSON异常

// ================== OkHttp网络库导入 ==================
import okhttp3.Call;                                // HTTP调用接口
import okhttp3.Callback;                            // HTTP回调接口
import okhttp3.MediaType;                           // 媒体类型
import okhttp3.MultipartBody;                       // 多部分请求体
import okhttp3.OkHttpClient;                        // OkHttp客户端
import okhttp3.Request;                             // HTTP请求
import okhttp3.RequestBody;                         // 请求体
import okhttp3.Response;                            // HTTP响应
import okhttp3.ResponseBody;                        // 响应体

/**
 * 主活动类 - 传感器测试应用
 * 
 * 功能描述：
 * 1. 磁传感器测试：通过CPUBench和MagnetometerMonitor进行磁传感器数据采集和CPU性能测试
 * 2. 振动传感器测试：通过加速度传感器采集振动数据，配合振动器进行测试
 * 3. 数据上传：将采集的传感器数据上传到服务器进行分析和可视化
 * 4. 连续测试：支持多次重复测试功能
 * 
 * 实现接口：
 * - SensorEventListener：监听传感器数据变化
 * 
 * @author 开发者
 * @version 1.0
 * @since Android API 21+
 */
public class MainActivity extends AppCompatActivity {
    
    // ================== 磁传感器相关组件 ==================
    /** CPU性能测试基准类，用于控制磁传感器测试流程 */
    private CPUBench cpuBench;
    
    /** 磁力计监控器，负责磁传感器数据采集和记录 */
    private MagnetometerMonitor magnetometer;
    
    /** CPU使用率监控器，负责实时监控CPU使用率 */
    private CPUMonitor cpuMonitor;
    
    /** 磁传感器数据显示文本视图 */
    private TextView magnetometerDisplay;
    
    /** 线程数量显示文本视图 */
    private TextView threadCountDisplay;
    
    
    /** CPU使用率显示文本视图 */
    private TextView cpuUsageDisplay;
    
    /** 采样率显示文本视图 */
    private TextView samplingRateDisplay;

    // ================== 振动传感器相关组件 ==================
    
    /** 振动性能测试类，用于控制振动传感器测试流程 */
    private VibrationBench vibrationBench;
    
    /** 振动传感器监控器，负责加速度传感器数据采集和记录 */
    private VibrationMonitor vibrationMonitor;
    
    /** X轴加速度值显示文本视图 */
    private TextView xValue;
    
    /** Y轴加速度值显示文本视图 */
    private TextView yValue;
    
    /** Z轴加速度值显示文本视图 */
    private TextView zValue;
    
    /** 磁传感器状态信息显示文本视图 */
    private TextView magneticStatusText;
    
    /** 振动传感器状态信息显示文本视图 */
    private TextView vibrationStatusText;
    
    /** 测试状态标志，true表示正在测试中 */
    private boolean isTesting = false;
    
    /** 测试开始时间戳（毫秒） */
    private long testStartTime;
    
    /** 当前测试轮次编号 */
    private int testRound = 1;
    
    /** 主线程处理器，用于在后台线程中更新UI */
    private Handler mainHandler;
    
    /** 传感器采样率常量：100Hz */
    private static final int SENSOR_SAMPLING_RATE_HZ = 100;
    
    /** 传感器延迟常量：微秒单位，根据采样率计算得出 */
    private static final int SENSOR_DELAY_MICROSECONDS = 1000000 / SENSOR_SAMPLING_RATE_HZ;
    
    /** 权限请求码，用于存储权限请求的标识 */
    private static final int PERMISSION_REQUEST_CODE = 1001;

    // ================== 共享UI组件 ==================
    /** 开始测试按钮 */
    private Button startButton;
    
    /** 停止测试按钮 */
    private Button stopButton;
    
    
    // ================== 参数设置UI组件 ==================
    /** 原子时间输入框 */
    private EditText atomTimeInput;
    
    /** 总时长输入框 */
    private EditText totalDurationInput;
    
    /** 任务1序列输入框 */
    private EditText task1Input;
    
    /** 任务2序列输入框 */
    private EditText task2Input;
    
    /** 任务顺序输入框 */
    private EditText taskSeqInput;
    
    /** 震动序列输入框 */
    private EditText vibrationSeqInput;
    
    /** 重复次数输入框 */
    private EditText repeatCountInput;
    
    /** 获取服务器配置按钮 */
    private Button fetchConfigBtn;
    
    /** 磁传感器图表显示 */
    private ImageView magneticPlotView;
    
    /** 振动传感器图表显示 */
    private ImageView vibrationPlotView;
    
    /** 日志输出文本视图 */
    private TextView loggingText;
    
    /** 磁传感器测试完成标志，true表示磁传感器测试已完成 */
    private boolean magneticTestCompleted = false;
    
    /** 振动传感器测试完成标志，true表示振动传感器测试已完成 */
    private boolean vibrationTestCompleted = false;

    // ================== 连续测试相关变量 ==================
    /** 是否启用连续测试模式 */
    private boolean isContinuousTesting = false;
    
    /** 总测试次数 */
    private int totalTestCount = 100;
    
    /** 当前已完成的测试次数 */
    private int completedTestCount = 0;
    
    /** 测试间隔时间（毫秒） */
    private int testInterval = 1000; // 默认2秒间隔
    
    /** 配置获取状态标志 */
    private boolean magneticConfigFetched = false;
    private boolean vibrationConfigFetched = false;
    private boolean isFetchingConfig = false;

    // ================== 网络相关配置 ==================
    /** 服务器基础URL地址 */
    private static final String SERVER_BASE_URL = "http://8.134.168.74:8080/";
    
    /** OkHttp客户端实例，用于网络请求 */
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Activity创建时的回调方法
     * 
     * 功能：
     * 1. 设置布局文件
     * 2. 初始化主线程处理器
     * 3. 初始化UI组件
     * 4. 初始化传感器系统
     * 5. 初始化振动器服务
     * 6. 检查存储权限
     * 
     * @param savedInstanceState 保存的实例状态，用于Activity重建时恢复数据
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // 使用合并后的布局文件

        // 初始化主线程处理器，用于在后台线程中更新UI
        mainHandler = new Handler(Looper.getMainLooper());

        // 初始化UI组件，包括按钮、文本视图等
        initUI();

        // 检查存储权限，确保可以保存测试数据到外部存储
        checkStoragePermission();
        
        // 启动CPU使用率监控
        cpuMonitor.startMonitoring();
    }

    /**
     * 初始化UI组件和事件监听器
     * 
     * 功能：
     * 1. 绑定所有UI组件到对应的视图
     * 2. 初始化磁传感器和CPU监控模块
     * 3. 设置各种数据更新监听器
     * 4. 配置按钮点击事件
     * 5. 设置初始UI状态
     */
    private void initUI() {
        // ================== 磁传感器相关UI组件绑定 ==================
        magnetometerDisplay = findViewById(R.id.magnetometerDisplay);      // 磁传感器数据显示
        threadCountDisplay = findViewById(R.id.threadCountDisplay);        // 线程数量显示
        cpuUsageDisplay = findViewById(R.id.cpuUsageDisplay);              // CPU使用率显示
        samplingRateDisplay = findViewById(R.id.samplingRateDisplay);      // 采样率显示

        // ================== 振动传感器相关UI组件绑定 ==================
        xValue = findViewById(R.id.x_value);                               // X轴加速度值显示
        yValue = findViewById(R.id.y_value);                               // Y轴加速度值显示
        zValue = findViewById(R.id.z_value);                               // Z轴加速度值显示
        
        // ================== 状态显示UI组件绑定 ==================
        magneticStatusText = findViewById(R.id.magnetic_status_text);      // 磁传感器状态显示
        vibrationStatusText = findViewById(R.id.vibration_status_text);    // 振动传感器状态显示

        // ================== 共享UI组件绑定 ==================
        startButton = findViewById(R.id.startBtn);                         // 开始测试按钮
        stopButton = findViewById(R.id.stop_button);                       // 停止测试按钮

        // ================== 参数设置UI组件绑定 ==================
        atomTimeInput = findViewById(R.id.atom_time_input);                // 原子时间输入框
        totalDurationInput = findViewById(R.id.total_duration_input);      // 总时长输入框
        task1Input = findViewById(R.id.task1_input);                       // 任务1序列输入框
        task2Input = findViewById(R.id.task2_input);                       // 任务2序列输入框
        taskSeqInput = findViewById(R.id.task_seq_input);                  // 任务顺序输入框
        vibrationSeqInput = findViewById(R.id.vibration_seq_input);        // 震动序列输入框
        repeatCountInput = findViewById(R.id.repeat_count_input);           // 重复次数输入框
        fetchConfigBtn = findViewById(R.id.fetchConfigBtn);                // 获取服务器配置按钮
        
        // ================== 图表显示UI组件绑定 ==================
        magneticPlotView = findViewById(R.id.magnetic_plot_view);          // 磁传感器图表显示
        vibrationPlotView = findViewById(R.id.vibration_plot_view);        // 振动传感器图表显示
        
        // ================== 日志输出UI组件绑定 ==================
        loggingText = findViewById(R.id.logging_text);                      // 日志输出文本视图

        // ================== 初始化传感器和监控模块 ==================
        cpuBench = new CPUBench();                                         // 创建CPU性能测试基准
        magnetometer = new MagnetometerMonitor(this);                      // 创建磁力计监控器
        cpuMonitor = new CPUMonitor();                                     // 创建CPU监控器
        vibrationBench = new VibrationBench(this);                         // 创建振动性能测试基准
        vibrationMonitor = new VibrationMonitor(this);                     // 创建振动传感器监控器

        // ================== 设置磁传感器相关监听器 ==================
        
        // 设置磁传感器数据更新监听器，当有新数据时更新显示
        magnetometer.setOnDataUpdateListener(this::updateMagnetometerData);
        
        // 将磁力计监控器关联到CPU测试基准
        cpuBench.setMagnetometer(magnetometer);
        
        // 设置线程数量更新监听器，当线程数变化时更新显示
        cpuBench.setOnThreadCountListener(this::updateThreadCount);
        
        // 设置磁传感器测试完成监听器，当测试完成时处理后续逻辑
        cpuBench.setOnTestFinishedListener(this::onMagneticTestFinished);
        
        // 设置CPU使用率更新监听器，定期更新CPU使用率显示
        cpuMonitor.setOnCpuUsageUpdateListener(usage -> {
            runOnUiThread(() -> cpuUsageDisplay
                    .setText(String.format("CPU使用率: %.2f%%", usage * 100)));
        });
        
        // 设置采样率更新监听器，当采样率变化时更新显示
        magnetometer.setOnSamplingRateListener(rate -> {
            runOnUiThread(() -> {
                samplingRateDisplay.setText(
                        String.format(Locale.getDefault(),
                                "采样率: %.1f Hz", rate)
                );
            });
        });
        
        // ================== 设置振动传感器相关监听器 ==================
        
        // 将振动监控器关联到振动测试类
        vibrationBench.setVibrationMonitor(vibrationMonitor);
        
        // 设置振动传感器数据更新监听器，当有新数据时更新显示
        vibrationMonitor.setOnDataUpdateListener((x, y, z) -> {
            runOnUiThread(() -> {
                xValue.setText("X轴: " + String.format("%.3f", x));
                yValue.setText("Y轴: " + String.format("%.3f", y));
                zValue.setText("Z轴: " + String.format("%.3f", z));
            });
        });
        
        
        // 设置振动传感器状态更新监听器
        vibrationBench.setOnStatusUpdateListener(this::updateVibrationStatus);
        
        // 设置振动传感器测试完成监听器
        vibrationBench.setOnTestFinishedListener(this::onVibrationTestFinished);

        // ================== 设置按钮点击事件 ==================
        startButton.setOnClickListener(v -> startTest());                  // 开始测试按钮点击事件
        stopButton.setOnClickListener(v -> stopCombinedTest());            // 停止测试按钮点击事件
        // 删除手动获取配置按钮的点击事件，改为自动获取
        fetchConfigBtn.setVisibility(View.GONE);                          // 隐藏手动获取配置按钮

        // ================== 设置初始UI状态 ==================
        updateMagneticStatus("准备就绪");                                   // 设置磁传感器初始状态
        updateVibrationStatus("准备就绪");                                  // 设置振动传感器初始状态
        
        // ================== 设置重复次数输入框默认值 ==================
        repeatCountInput.setText(String.valueOf(totalTestCount));            // 设置默认重复次数为1
    }

    /**
     * 检查存储权限
     * 
     * 功能：
     * 检查应用是否具有写入外部存储的权限
     * 如果没有权限，则请求用户授权
     * 权限用于保存测试数据到外部存储
     */
    private void checkStoragePermission() {
        // 检查是否已有写入外部存储的权限
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            // 如果没有权限，请求用户授权
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
        }
    }

    // ================== 测试控制逻辑 ==================
    
    /**
     * 开始测试（磁传感器 + 振动传感器）
     * 
     * 功能：
     * 1. 检查当前是否已有测试在进行
     * 2. 从UI获取重复次数设置（支持单次或连续测试）
     * 3. 自动从服务器获取配置
     * 4. 等待配置获取完成后启动测试
     * 
     * 验证逻辑：
     * - 如果已有测试在进行，显示提示并返回
     */
    private void startTest() {
        // 检查是否已有测试在进行
        if (isTesting) {
            logMessage("测试正在进行中");
            return;
        }
        
        // 检查是否正在获取配置
        if (isFetchingConfig) {
            logMessage("正在获取配置，请稍候...");
            return;
        }

        // ================== 获取重复次数设置 ==================
        try {
            totalTestCount = Integer.parseInt(repeatCountInput.getText().toString());
            if (totalTestCount <= 0) {
                totalTestCount = 1;
                repeatCountInput.setText("1");
            }
        } catch (NumberFormatException e) {
            totalTestCount = 1;
            repeatCountInput.setText("1");
        }

        // ================== 设置连续测试模式 ==================
        isContinuousTesting = (totalTestCount > 1);
        completedTestCount = 0;

        // ================== 更新UI状态 ==================
        startButton.setEnabled(false);       // 禁用开始按钮
        stopButton.setEnabled(false);        // 禁用停止按钮（等待配置获取）
        
        updateMagneticStatus("正在从服务器获取配置...");
        updateVibrationStatus("正在从服务器获取配置...");
        logMessage("开始从服务器获取配置...");

        // ================== 重置配置获取状态 ==================
        magneticConfigFetched = false;
        vibrationConfigFetched = false;
        isFetchingConfig = true;

        // ================== 自动从服务器获取配置 ==================
        fetchConfigFromServerForTest();
    }
    
    /**
     * 从服务器获取配置（用于测试启动）
     * 配置获取完成后自动开始测试
     */
    private void fetchConfigFromServerForTest() {
        // 并行获取两种配置
        fetchMagneticConfigFromServerForTest();
        fetchVibrationConfigFromServerForTest();
    }
    
    /**
     * 检查配置是否都已获取完成，如果是则开始测试
     */
    private void checkConfigFetchedAndStartTest() {
        if (magneticConfigFetched && vibrationConfigFetched) {
            isFetchingConfig = false;
            logMessage("配置获取完成，开始测试");
            
            // ================== 设置测试状态 ==================
            isTesting = true;                    // 标记测试正在进行
            
            // ================== 更新UI状态 ==================
            stopButton.setEnabled(true);         // 启用停止按钮
            
            if (isContinuousTesting) {
                updateMagneticStatus("正在开始连续测试 (1/" + totalTestCount + ")...");
                updateVibrationStatus("正在开始连续测试 (1/" + totalTestCount + ")...");
            } else {
                updateMagneticStatus("正在开始测试...");
                updateVibrationStatus("正在开始测试...");
            }

            // 开始测试
            startSingleCombinedTest();
        }
    }

    /**
     * 开始单次组合测试
     * 
     * 详细执行流程：
     * 1. 更新UI状态显示
     *    - 显示"正在开始测试..."信息
     * 
     * 2. 重置传感器数据存储和完成标志
     *    - 清空传感器数据列表（sensorDataList.clear()）
     *    - 重置时间戳记录（lastSensorTimestamp = 0）
     *    - 清空采样率记录（samplingRates.clear()）
     *    - 重置完成标志
     * 
     * 3. 并行启动两种传感器测试
     *    - 磁传感器测试：使用本地参数启动
     *    - 振动传感器测试：使用本地参数启动
     * 
     * 4. 并行数据采集
     *    - 两种传感器同时开始工作
     *    - 磁传感器记录磁场变化数据
     *    - 振动传感器记录加速度数据
     *    - 数据采集时间同步，便于后续分析
     * 
     * 5. 测试协调
     *    - 两种测试独立进行，互不干扰
     *    - 测试完成后会调用handleTestCompletion()
     * 
     * 注意：
     * - 此方法会同时启动两种传感器的测试，实现真正的并行数据采集
     * - 每次调用都会重置数据存储，确保测试数据的独立性
     */
    private void startSingleCombinedTest() {
        // ================== 步骤1: 更新UI状态 ==================
        updateMagneticStatus("正在开始测试...");
        updateVibrationStatus("正在开始测试...");

        // ================== 步骤2: 重置传感器数据存储和完成标志 ==================
        vibrationMonitor.clearData();        // 清空传感器数据列表
        magneticTestCompleted = false;       // 重置磁传感器完成标志
        vibrationTestCompleted = false;      // 重置振动传感器完成标志

        // ================== 步骤3: 并行启动两种传感器测试 ==================
        // 使用本地参数启动测试
        startMagneticTestWithLocalParams();      // 使用本地参数启动磁传感器测试
        startVibrationTestWithLocalParams();     // 使用本地参数启动振动传感器测试
    }

    /**
     * 停止组合测试
     * 
     * 功能：
     * 1. 检查测试状态
     * 2. 停止所有传感器测试
     * 3. 停止振动器
     * 4. 停止连续测试模式
     * 5. 更新UI状态
     * 6. 显示测试完成统计
     * 
     * 注意：此方法会完全停止所有测试活动并重置UI状态
     */
    private void stopCombinedTest() {
        // 检查是否正在测试
        if (!isTesting) {
            return;
        }

        // ================== 设置测试状态 ==================
        isTesting = false;           // 标记测试已停止
        isContinuousTesting = false; // 停止连续测试模式

        // ================== 停止磁传感器测试 ==================
        magnetometer.stopRecording();  // 停止磁传感器数据记录
        cpuBench.stopTest();           // 停止CPU性能测试

        // ================== 停止振动传感器测试 ==================
        vibrationBench.stopTest();     // 停止振动测试

        // ================== 更新UI状态 ==================
        runOnUiThread(() -> {
            startButton.setEnabled(true);      // 启用开始按钮
            stopButton.setEnabled(false);      // 禁用停止按钮
            updateMagneticStatus("测试已停止");
            updateVibrationStatus("测试已停止");
            
            // 显示停止测试的提示信息
            if (completedTestCount > 0) {
                logMessage("测试已停止！已完成 " + completedTestCount + " 次测试");
            } else {
                logMessage("测试已停止！");
            }
        });
    }

    // ================== 磁传感器测试逻辑 ==================
    


    private void onMagneticTestFinished() {
        magnetometer.stopRecording();
        // 上传磁传感器数据到服务器
        uploadMagneticSensorData();
    }

    /**
     * 上传磁传感器数据到服务器
     * 
     * 功能：
     * 1. 获取磁传感器生成的CSV文件
     * 2. 将文件上传到服务器
     * 3. 显示上传结果提示
     * 4. 处理测试完成逻辑
     */
    private void uploadMagneticSensorData() {
        File csvFile = magnetometer.getOutputCsvFile();
        if (csvFile == null || !csvFile.exists()) {
            // 设置磁传感器测试完成标志
            magneticTestCompleted = true;
            // 更新磁传感器完成状态
            runOnUiThread(() -> {
                updateMagneticStatus("磁传感器测试完成");
                logMessage("磁传感器数据上传失败: CSV文件不存在");
            });
            // 检查是否两个传感器都完成
            if (magneticTestCompleted && vibrationTestCompleted) {
                handleTestCompletion();
            }
            return;
        }

        new Thread(() -> {
            try {
                // 创建多部分请求体
                RequestBody fileBody = RequestBody.create(MediaType.parse("text/csv"), csvFile);
                RequestBody requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("file", "magnetic_data.csv", fileBody)
                        .addFormDataPart("device_info", getDeviceInfo())
                        .addFormDataPart("test_round", String.valueOf(testRound))
                    .addFormDataPart("sampling_rate", String.valueOf(magnetometer.getAverageSamplingRate()))
                        .build();

                Request request = new Request.Builder()
                        .url(SERVER_BASE_URL + "magnetic/upload_data")
                        .post(requestBody)
                        .build();

                try (Response response = client.newCall(request).execute()) {
                    if (response.isSuccessful()) {
                        String responseBody = response.body().string();
                        runOnUiThread(() -> {
                            updateMagneticStatus("磁传感器数据已上传到服务器");
                            logMessage("磁传感器数据上传成功");
                        });
                    } else {
                        String errorMsg = "服务器响应错误: " + response.code();
                        throw new IOException(errorMsg);
                    }
                }

            } catch (Exception e) {
                Log.e("MainActivity", "磁传感器数据上传失败: " + e.getMessage(), e);
                final String errorMessage = e.getMessage();
                runOnUiThread(() -> {
                    updateMagneticStatus("磁传感器数据上传失败");
                    logMessage("磁传感器数据上传失败: " + errorMessage);
                });
            } finally {
                // 无论成功失败都设置磁传感器测试完成标志
                magneticTestCompleted = true;
                // 更新磁传感器完成状态
                runOnUiThread(() -> {
                    updateMagneticStatus("磁传感器测试完成");
                });
                // 检查是否两个传感器都完成
                if (magneticTestCompleted && vibrationTestCompleted) {
                    handleTestCompletion();
                }
            }
        }).start();
    }

    /**
     * 下载磁传感器数据到本地
     * 
     * 功能：
     * 1. 获取磁传感器生成的CSV文件
     * 2. 将文件复制到下载目录
     * 3. 显示保存成功提示
     * 4. 处理测试完成逻辑
     */
    private void downloadMagneticSensorDataToLocal() {
        File csvFile = magnetometer.getOutputCsvFile();
        if (csvFile == null || !csvFile.exists()) {
            runOnUiThread(() -> {
                logMessage("没有可保存的磁传感器数据");
            });
            // 设置磁传感器测试完成标志
            magneticTestCompleted = true;
            // 更新磁传感器完成状态
            runOnUiThread(() -> {
                updateMagneticStatus("磁传感器测试完成");
            });
            // 检查是否两个传感器都完成
            if (magneticTestCompleted && vibrationTestCompleted) {
                handleTestCompletion();
            }
            return;
        }

        new Thread(() -> {
            try {
                // 创建下载目录
                File downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!downloadDir.exists()) {
                    downloadDir.mkdirs();
                }

                // 生成新的文件名（带时间戳）
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
                String fileName = "magnetic_test_" + sdf.format(new Date()) + ".csv";
                File targetFile = new File(downloadDir, fileName);

                // 复制文件到下载目录
                copyFile(csvFile, targetFile);

                runOnUiThread(() -> {
                    logMessage("磁传感器数据已保存到: " + targetFile.getAbsolutePath());
                    updateMagneticStatus("磁传感器数据已保存: " + fileName);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    logMessage("磁传感器数据保存失败: " + e.getMessage());
                });
            } finally {
            // 无论成功失败都设置磁传感器测试完成标志
            magneticTestCompleted = true;
            // 更新磁传感器完成状态
            runOnUiThread(() -> {
                updateMagneticStatus("磁传感器测试完成");
            });
            // 检查是否两个传感器都完成
            if (magneticTestCompleted && vibrationTestCompleted) {
                handleTestCompletion();
            }
            }
        }).start();
    }

    /**
     * 复制文件
     * 
     * @param source 源文件
     * @param target 目标文件
     * @throws IOException 文件操作异常
     */
    private void copyFile(File source, File target) throws IOException {
        try (FileInputStream fis = new FileInputStream(source);
             FileOutputStream fos = new FileOutputStream(target)) {
            
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
    }


    // ================== 振动传感器测试逻辑 ==================
    
    /**
     * 振动测试完成回调
     * 
     * 功能：
     * 当振动测试完成时，上传振动传感器数据到服务器
     */
    private void onVibrationTestFinished() {
        vibrationMonitor.stopRecording();
        // 上传振动传感器数据到服务器
        saveVibrationDataToCSVAndUpload();
    }

    /**
     * 上传振动传感器数据到服务器
     * 
     * 功能：
     * 1. 获取振动传感器生成的CSV文件
     * 2. 将文件上传到服务器
     * 3. 显示上传结果提示
     * 4. 处理测试完成逻辑
     */
    private void saveVibrationDataToCSVAndUpload() {
        File csvFile = vibrationMonitor.getOutputCsvFile();
        if (csvFile == null || !csvFile.exists()) {
            // 设置振动传感器测试完成标志
            vibrationTestCompleted = true;
            // 更新振动传感器完成状态
            runOnUiThread(() -> {
                updateVibrationStatus("振动传感器测试完成");
                logMessage("振动传感器数据上传失败: CSV文件不存在");
            });
            // 检查是否两个传感器都完成
            if (magneticTestCompleted && vibrationTestCompleted) {
                handleTestCompletion();
            }
            return;
        }

        new Thread(() -> {
            try {
                // 创建多部分请求体
                RequestBody fileBody = RequestBody.create(MediaType.parse("text/csv"), csvFile);
                RequestBody requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("file", "vibration_data.csv", fileBody)
                        .addFormDataPart("device_info", getDeviceInfo())
                        .addFormDataPart("test_round", String.valueOf(testRound))
                        .addFormDataPart("sampling_rate", String.valueOf(vibrationMonitor.getAverageSamplingRate()))
                        .build();

                Request request = new Request.Builder()
                        .url(SERVER_BASE_URL + "vibration/upload_data")
                        .post(requestBody)
                        .build();

                try (Response response = client.newCall(request).execute()) {
                    if (response.isSuccessful()) {
                        String responseBody = response.body().string();
                        runOnUiThread(() -> {
                            updateVibrationStatus("振动传感器数据已上传到服务器");
                            logMessage("振动传感器数据上传成功");
                        });
                    } else {
                        String errorMsg = "服务器响应错误: " + response.code();
                        throw new IOException(errorMsg);
                    }
                }

            } catch (Exception e) {
                Log.e("MainActivity", "振动传感器数据上传失败: " + e.getMessage(), e);
                final String errorMessage = e.getMessage();
                runOnUiThread(() -> {
                    updateVibrationStatus("振动数据上传失败: " + errorMessage);
                    logMessage("振动传感器数据上传失败: " + errorMessage);
                });
            } finally {
                // 无论成功失败都设置振动传感器测试完成标志
                vibrationTestCompleted = true;
                // 更新振动传感器完成状态
                runOnUiThread(() -> {
                    updateVibrationStatus("振动传感器测试完成");
                });
                // 检查是否两个传感器都完成
                if (magneticTestCompleted && vibrationTestCompleted) {
                    handleTestCompletion();
                }
            }
        }).start();
    }

    /**
     * 保存震动传感器数据到CSV文件并下载到本地
     * 
     * 功能：
     * 1. 检查传感器数据是否为空
     * 2. 创建CSV文件并写入数据
     * 3. 保存到下载目录
     * 4. 显示保存成功提示
     */
    private void saveVibrationDataToCSVAndDownload() {
        final List<VibrationMonitor.SensorData> dataSnapshot = vibrationMonitor.getSensorDataList();

        if (dataSnapshot.isEmpty()) {
            runOnUiThread(() -> {
                updateVibrationStatus("振动传感器无数据可保存");
            });
            // 设置振动传感器测试完成标志
            vibrationTestCompleted = true;
            // 更新振动传感器完成状态
            runOnUiThread(() -> {
                updateVibrationStatus("振动传感器测试完成");
            });
            // 检查是否两个传感器都完成
            if (magneticTestCompleted && vibrationTestCompleted) {
                handleTestCompletion();
            }
            return;
        }

        new Thread(() -> {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
                String fileName = "vibration_test_" + sdf.format(new Date()) + ".csv";
                File downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);

                if (!downloadDir.exists()) {
                    downloadDir.mkdirs();
                }

                File file = new File(downloadDir, fileName);
                
                // 直接使用已存在的文件
                File csvFile = vibrationMonitor.getOutputCsvFile();
                
                if (csvFile != null && csvFile.exists()) {
                    // 复制文件到下载目录
                    copyFile(csvFile, file);
                    
                    runOnUiThread(() -> {
                        updateVibrationStatus("振动数据已保存: " + fileName);
                    });
                } else {
                    throw new IOException("CSV文件不存在");
                }

            } catch (IOException e) {
                Log.e("MainActivity", "保存振动CSV文件失败", e);
                runOnUiThread(() -> {
                    updateVibrationStatus("振动数据保存失败: " + e.getMessage());
                });
            } finally {
            // 无论成功失败都设置振动传感器测试完成标志
            vibrationTestCompleted = true;
            // 更新振动传感器完成状态
            runOnUiThread(() -> {
                updateVibrationStatus("振动传感器测试完成");
            });
            // 检查是否两个传感器都完成
            if (magneticTestCompleted && vibrationTestCompleted) {
                handleTestCompletion();
            }
            }
        }).start();
    }



    // ================== 通用方法 ==================
    
    /**
     * 检查是否应该继续测试
     * 
     * @return true表示应该继续测试，false表示测试完成
     */
    private boolean shouldContinueTesting() {
        return isContinuousTesting && completedTestCount < totalTestCount;
    }

    /**
     * 增加测试计数
     */
    private void incrementTestCount() {
        completedTestCount++;
    }

    /**
     * 处理测试完成逻辑
     * 
     * 详细执行流程：
     * 1. 检查连续测试状态
     *    - 如果isContinuousTesting为true且未达到总测试次数
     *    - 延迟2秒后开始下一次测试
     * 
     * 2. 连续测试处理
     *    - 使用Handler.postDelayed()延迟2秒
     *    - 调用startSingleCombinedTest()开始下一次测试
     *    - 保持连续测试状态不变
     * 
     * 3. 测试完成处理
     *    - 如果连续测试完成或单次测试完成
     *    - 设置isContinuousTesting为false
     *    - 重置UI状态到初始状态
     * 
     * 4. UI状态重置
     *    - 启用开始按钮，允许重新开始测试
     *    - 禁用停止按钮，因为测试已结束
     *    - 启用重复次数输入框，允许修改测试次数
     *    - 重置进度条为0
     * 
     * 5. 自动生成图表
     *    - 测试完成后自动下载并显示磁传感器图表
     *    - 测试完成后自动下载并显示振动传感器图表
     *    - 显示图表生成状态提示
     * 
     * 6. 完成提示
     *    - 如果所有测试都完成，显示完成统计信息
     *    - 显示总共执行的测试次数
     *    - 使用日志框输出测试完成信息
     * 
     * 注意：
     * - 此方法在磁传感器和振动传感器测试都完成后被调用
     * - 支持单次测试和连续测试两种模式
     * - 连续测试模式下会自动开始下一次测试
     * - 测试完成后会自动生成并显示数据图表
     */
    private void handleTestCompletion() {
        Log.d("MainActivity", "handleTestCompletion() - 第 " + (completedTestCount + 1) + " 次测试完成");
        
        // 增加测试计数
        incrementTestCount();
        
        // 每次测试完成后都立即上传数据并下载图片
        runOnUiThread(() -> {
            updateMagneticStatus("正在上传第 " + completedTestCount + " 次测试数据...");
            updateVibrationStatus("正在上传第 " + completedTestCount + " 次测试数据...");
        });
        
        // 延迟1秒后开始上传数据和下载图片（确保数据上传完成）
        mainHandler.postDelayed(() -> {
            // 下载图片 - 暂时注释掉
            //downloadMagneticPlot();
            //downloadVibrationPlot();
            
            // 检查是否应该继续测试
            if (shouldContinueTesting() && isContinuousTesting) {
                // 连续测试模式：延迟后开始下一次测试
                runOnUiThread(() -> {
                    updateMagneticStatus("准备下一次测试 (" + completedTestCount + "/" + totalTestCount + ")");
                    updateVibrationStatus("准备下一次测试 (" + completedTestCount + "/" + totalTestCount + ")");
                });
                
                // 延迟testInterval毫秒后开始下一次测试
                mainHandler.postDelayed(() -> {
                    if (isContinuousTesting && isTesting) {
                        startSingleCombinedTest();
                    }
                }, testInterval);
                
            } else {
                // 所有测试完成
                isContinuousTesting = false;
                isTesting = false;
                
                runOnUiThread(() -> {
                    startButton.setEnabled(true);
                    stopButton.setEnabled(false);
                    
                    // 显示完成统计
                    logMessage("所有测试完成！共执行了 " + completedTestCount + " 次测试");
                });
                
                // 所有测试完成后，向服务器发送验证请求，判断本机是不是虚拟机
                requestVMVerification();
            }
        }, 1000); // 延迟1秒，确保数据上传完成
    }

    private void resetUI() {
        runOnUiThread(() -> {
            startButton.setEnabled(true);
        });
    }

    private List<Integer> parseJsonArray(JSONArray jsonArray) throws JSONException {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            list.add(jsonArray.getInt(i));
        }
        return list;
    }

    /**
     * 解析逗号分隔的字符串为整数列表
     * 
     * @param input 逗号分隔的字符串，如 "1,2,3,4,5"
     * @return 整数列表
     */
    private List<Integer> parseCommaSeparatedString(String input) {
        List<Integer> list = new ArrayList<>();
        if (input != null && !input.trim().isEmpty()) {
            String[] parts = input.split(",");
            for (String part : parts) {
                try {
                    list.add(Integer.parseInt(part.trim()));
                } catch (NumberFormatException e) {
                    // 忽略无效的数字
                }
            }
        }
        return list;
    }

    /**
     * 解析逗号分隔的字符串为整数数组
     * 
     * @param input 逗号分隔的字符串，如 "1,0,1,0,1"
     * @return 整数数组
     */
    private int[] parseCommaSeparatedStringToArray(String input) {
        List<Integer> list = parseCommaSeparatedString(input);
        int[] array = new int[list.size()];
        for (int i = 0; i < list.size(); i++) {
            array[i] = list.get(i);
        }
        return array;
    }

    /**
     * 从UI获取磁传感器测试参数
     * 
     * @return 磁传感器测试参数对象
     */
    private MagneticTestParams getMagneticTestParams() {
        MagneticTestParams params = new MagneticTestParams();
        
        try {
            params.atomTime = Integer.parseInt(atomTimeInput.getText().toString());
        } catch (NumberFormatException e) {
            params.atomTime = 1000; // 默认值
        }
        
        try {
            params.totalDuration = Integer.parseInt(totalDurationInput.getText().toString());
        } catch (NumberFormatException e) {
            params.totalDuration = 30000; // 默认值
        }
        
        params.task1 = parseCommaSeparatedString(task1Input.getText().toString());
        params.task2 = parseCommaSeparatedString(task2Input.getText().toString());
        params.taskSeq = parseCommaSeparatedString(taskSeqInput.getText().toString());
        
        return params;
    }

    /**
     * 从UI获取震动传感器测试参数
     * 
     * @return 震动序列数组
     */
    private int[] getVibrationTestParams() {
        return parseCommaSeparatedStringToArray(vibrationSeqInput.getText().toString());
    }

    /**
     * 磁传感器测试参数类
     */
    private static class MagneticTestParams {
        int atomTime;
        int totalDuration;
        List<Integer> task1;
        List<Integer> task2;
        List<Integer> taskSeq;
    }

    /**
     * 使用本地参数启动磁传感器测试
     */
    private void startMagneticTestWithLocalParams() {
        try {
            // 从UI获取磁传感器测试参数
            MagneticTestParams params = getMagneticTestParams();
            
            // 验证参数
            if (params.task1.isEmpty() || params.task2.isEmpty() || params.taskSeq.isEmpty()) {
                runOnUiThread(() -> {
                    logMessage("磁传感器参数不能为空");
                });
                return;
            }
            
            // 启动磁传感器测试
            runOnUiThread(() -> {
                updateMagneticStatus("使用本地参数启动磁传感器测试");
                magnetometer.startRecording();
                testStartTime = System.currentTimeMillis();
                cpuBench.startTest(params.task1, params.task2, params.taskSeq, 
                                 params.atomTime, params.totalDuration);
            });
            
        } catch (Exception e) {
            runOnUiThread(() -> {
                logMessage("磁传感器参数解析错误: " + e.getMessage());
            });
        }
    }

    /**
     * 使用本地参数启动振动传感器测试
     */
    private void startVibrationTestWithLocalParams() {
        try {
            // 从UI获取振动传感器测试参数
            int[] sequence = getVibrationTestParams();
            
            // 验证参数
            if (sequence.length == 0) {
                runOnUiThread(() -> {
                    logMessage("振动序列不能为空");
                });
                return;
            }
            
            // 启动振动传感器测试
            runOnUiThread(() -> {
                updateVibrationStatus("使用本地参数启动振动传感器测试");
                vibrationMonitor.startRecording();
                vibrationMonitor.setTestRound(testRound);
                vibrationBench.startTest(sequence);
            });
            
        } catch (Exception e) {
            runOnUiThread(() -> {
                logMessage("振动传感器参数解析错误: " + e.getMessage());
            });
        }
    }


    /**
     * 更新磁传感器数据显示
     * 
     * 功能：
     * 在主线程中更新磁传感器数据的文本显示
     * 
     * @param data 要显示的磁传感器数据字符串
     */
    private void updateMagnetometerData(String data) {
        runOnUiThread(() -> magnetometerDisplay.setText(data));
    }

    /**
     * 更新线程数量显示
     * 
     * 功能：
     * 在主线程中更新当前活跃线程数量的显示
     * 
     * @param threadCount 当前线程数量
     */
    private void updateThreadCount(int threadCount) {
        runOnUiThread(() ->
                threadCountDisplay.setText("线程数: " + threadCount)
        );
    }



    /**
     * 更新磁传感器状态显示
     * 
     * @param status 要显示的状态信息
     */
    private void updateMagneticStatus(final String status) {
        runOnUiThread(() -> {
            magneticStatusText.setText("状态: " + status);
        });
    }

    /**
     * 更新振动传感器状态显示
     * 
     * @param status 要显示的状态信息
     */
    private void updateVibrationStatus(final String status) {
        runOnUiThread(() -> {
            vibrationStatusText.setText("状态: " + status);
        });
    }

    /**
     * 获取设备信息字符串
     * 
     * 功能：
     * 组合设备制造商、型号和Android版本信息
     * 用于服务器上传时的设备标识
     * 
     * @return 格式化的设备信息字符串，如："Samsung Galaxy S21 (Android 11)"
     */
    private String getDeviceInfo() {
        String manu = Build.MANUFACTURER;    // 设备制造商
        String model = Build.MODEL;          // 设备型号
        String ver = Build.VERSION.RELEASE;  // Android版本
        return manu + " " + model + " (Android " + ver + ")";
    }

    /**
     * 格式化文件大小
     * 
     * 功能：
     * 将字节数转换为易读的格式（B, KB, MB, GB）
     * 
     * @param size 文件大小（字节）
     * @return 格式化后的文件大小字符串，如："1.5 MB"
     */
    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format(Locale.getDefault(), "%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format(Locale.getDefault(), "%.2f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format(Locale.getDefault(), "%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * 向服务器发送验证请求（轮询），获取服务器侧的验证结果
     *
     * 当前服务端返回约定：
     * - 返回 "processing"：表示仍在处理中，客户端需延迟后重试
     * - 返回 "<device_model>"：表示最终结果（一个设备型号字符串），客户端结束轮询并展示
     *
     * 轮询策略：
    * - 最多重试5次
     * - 每次重试间隔约2.5秒
     * - 超时后给出提示
     *
     */
    private void requestVMVerification() {
        runOnUiThread(() -> {
            logMessage("开始向服务器发送虚拟机验证请求...");
        });
        
        new Thread(() -> {
            int maxRetries = 5;  // 最多重试5次
            int retryCount = 0;
            int retryDelay = 2500; // 每次重试延迟2.5秒
            
            while (retryCount < maxRetries) {
                try {
                    // 构建请求URL，需要对device_info进行URL编码
                    String deviceInfo = getDeviceInfo();
                    String encodedDeviceInfo = URLEncoder.encode(deviceInfo, "UTF-8");
                    String url = SERVER_BASE_URL + "auth/get_result?device_info=" + encodedDeviceInfo 
                            + "&test_round=" + testRound;
                    
                    Request request = new Request.Builder()
                            .url(url)
                            .get()
                            .build();
                    
                    try (Response response = client.newCall(request).execute()) {
                        if (response.isSuccessful()) {
                            String responseBody = response.body() != null ? response.body().string() : "";
                            String trimmed = responseBody == null ? "" : responseBody.trim();

                            // 服务器仅返回纯文本："processing" 或 "<device_model>"
                            if (trimmed.equalsIgnoreCase("processing")) {
                                // 正在处理中，需要重试
                                retryCount++;
                                final int currentRetryCount = retryCount;
                                final int finalMaxRetries = maxRetries;
                                runOnUiThread(() -> {
                                    logMessage("验证结果处理中，等待中... (" + currentRetryCount + "/" + finalMaxRetries + ")");
                                });

                                if (retryCount < maxRetries) {
                                    Thread.sleep(retryDelay);
                                    continue;
                                }

                                runOnUiThread(() -> {
                                    logMessage("验证请求超时：服务器处理时间过长");
                                });
                                return;
                            }

                            if (!trimmed.isEmpty()) {
                                handleVerificationResult(trimmed);
                                return;
                            }

                            runOnUiThread(() -> {
                                logMessage("验证请求失败: 服务器返回空响应");
                            });
                            return;
                        } else {
                            // HTTP错误
                            String errorMsg = "服务器响应错误: " + response.code();
                            runOnUiThread(() -> {
                                logMessage("验证请求失败: " + errorMsg);
                            });
                            return;
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    runOnUiThread(() -> {
                        logMessage("验证请求被中断");
                    });
                    return;
                } catch (Exception e) {
                    Log.e("MainActivity", "验证请求失败: " + e.getMessage(), e);
                    runOnUiThread(() -> {
                        logMessage("验证请求失败: " + e.getMessage());
                    });
                    return;
                }
            }
        }).start();
    }

    /**
     * 处理验证结果
     *
     * @param deviceModel 服务器返回的设备型号字符串
     */
    private void handleVerificationResult(String deviceModel) {
        runOnUiThread(() -> {
            String trimmed = deviceModel == null ? "" : deviceModel.trim();
            if (trimmed.isEmpty()) {
                logMessage("验证结果为空");
                return;
            }

            logMessage("验证结果：服务器返回设备型号 = " + trimmed);
        });
    }

    /**
     * 向日志框输出消息
     * 
     * 功能：
     * 在主线程中向日志框添加新的日志消息
     * 自动添加时间戳并换行
     * 自动滚动到底部显示最新日志
     * 
     * @param message 要输出的日志消息
     */
    private void logMessage(String message) {
        runOnUiThread(() -> {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
            String timestamp = sdf.format(new Date());
            String logEntry = "[" + timestamp + "] " + message + "\n";
            loggingText.append(logEntry);
            
            // 自动滚动到底部
            android.view.ViewParent parent = loggingText.getParent();
            if (parent instanceof android.widget.ScrollView) {
                android.widget.ScrollView scrollView = (android.widget.ScrollView) parent;
                scrollView.post(() -> scrollView.fullScroll(android.view.View.FOCUS_DOWN));
            }
        });
    }

    /**
     * 将输入流转换为字符串
     * 
     * 功能：
     * 读取输入流中的所有内容并转换为字符串
     * 用于处理服务器响应的文本数据
     * 
     * @param is 要转换的输入流
     * @return 输入流内容的字符串表示
     */
    private String convertStreamToString(InputStream is) {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();
        String line;
        try {
            // 逐行读取输入流内容
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                is.close();  // 关闭输入流
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return sb.toString();
    }

    /**
     * Activity恢复时的回调方法
     * 
     * 功能：
     * 1. 调用父类onResume方法
     * 2. 重新注册加速度传感器监听器
     * 
     * 注意：
     * - 使用SENSOR_DELAY_FASTEST获取最快的传感器数据更新
     * - 确保在Activity可见时能够接收传感器数据
     */
    @Override
    protected void onResume() {
        super.onResume();
        // 启动CPU使用率监控
        if (cpuMonitor != null) {
            cpuMonitor.startMonitoring();
        }
    }

    /**
     * Activity暂停时的回调方法
     * 
     * 功能：
     * 1. 调用父类onPause方法
     * 2. 注销所有传感器监听器
     * 
     * 注意：
     * - 在Activity不可见时停止传感器监听以节省电量
     * - 避免在后台继续消耗系统资源
     */
    @Override
    protected void onPause() {
        super.onPause();
        // 停止CPU使用率监控
        if (cpuMonitor != null) {
            cpuMonitor.stopMonitoring();
        }
    }

    /**
     * Activity销毁时的回调方法
     * 
     * 功能：
     * 1. 调用父类onDestroy方法
     * 2. 停止磁传感器监控
     * 3. 停止CPU性能测试
     * 4. 停止振动器
     * 
     * 注意：
     * - 确保在Activity销毁时清理所有资源
     * - 防止内存泄漏和资源浪费
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        
        // 停止磁传感器监控
        magnetometer.stop();
        
        // 停止CPU性能测试
        cpuBench.stopTest();
        
        // 停止振动测试
        vibrationBench.stopTest();
    }

    // ================== 服务器配置获取方法 ==================
    
    /**
     * 从服务器获取磁传感器和振动传感器配置（保留用于手动获取，但按钮已隐藏）
     * 
     * 功能：
     * 1. 检查测试状态，防止在测试期间获取配置
     * 2. 并行从服务器获取磁传感器和振动传感器配置
     * 3. 更新UI状态显示加载进度
     * 4. 处理获取过程中的错误
     */
    private void fetchConfigFromServer() {
        // 检查是否正在测试
        if (isTesting) {
            logMessage("测试正在进行中，无法获取配置");
            return;
        }
        
        // 显示加载状态
        fetchConfigBtn.setEnabled(false);
        fetchConfigBtn.setText("正在获取配置...");
        
        // 并行获取两种配置
        fetchMagneticConfigFromServer();
        fetchVibrationConfigFromServer();
    }
    
    /**
     * 从服务器获取磁传感器配置（用于手动获取）
     */
    private void fetchMagneticConfigFromServer() {
        Request request = new Request.Builder()
                .url(SERVER_BASE_URL + "magnetic/get_tasks")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("MainActivity", "磁传感器配置获取失败: " + e.getMessage(), e);
                runOnUiThread(() -> {
                    logMessage("磁传感器配置获取失败: " + e.getMessage());
                    resetFetchConfigButton();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String responseData = response.body().string();
                    Log.d("MainActivity", "磁传感器响应数据: " + responseData);
                    
                    JSONObject data = new JSONObject(responseData);

                    if ("success".equals(data.getString("status"))) {
                        // 解析并更新磁传感器配置
                        updateMagneticConfigFromServer(data);
                    } else {
                        throw new IOException("服务器返回状态错误: " + data.optString("status", "unknown"));
                    }
                } catch (Exception e) {
                    Log.e("MainActivity", "磁传感器配置解析错误", e);
                    runOnUiThread(() -> {
                        logMessage("磁传感器配置解析错误: " + e.getMessage());
                        resetFetchConfigButton();
                    });
                } finally {
                    response.close();
                }
            }
        });
    }
    
    /**
     * 从服务器获取振动传感器配置（用于手动获取）
     */
    private void fetchVibrationConfigFromServer() {
        Request request = new Request.Builder()
                .url(SERVER_BASE_URL + "vibration/get_sequences")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("MainActivity", "振动传感器配置获取失败: " + e.getMessage(), e);
                runOnUiThread(() -> {
                    logMessage("振动传感器配置获取失败: " + e.getMessage());
                    resetFetchConfigButton();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String responseData = response.body().string();
                    Log.d("MainActivity", "振动传感器响应数据: " + responseData);
                    
                    JSONArray jsonArray = new JSONArray(responseData);
                    
                    // 解析并更新振动传感器配置
                    updateVibrationConfigFromServer(jsonArray);
                    
                } catch (Exception e) {
                    Log.e("MainActivity", "振动传感器配置解析错误", e);
                    runOnUiThread(() -> {
                        logMessage("振动传感器配置解析错误: " + e.getMessage());
                        resetFetchConfigButton();
                    });
                } finally {
                    response.close();
                }
            }
        });
    }

    /**
     * 从服务器获取磁传感器配置（用于测试启动）
     */
    private void fetchMagneticConfigFromServerForTest() {
        Request request = new Request.Builder()
                .url(SERVER_BASE_URL + "magnetic/get_tasks")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("MainActivity", "磁传感器配置获取失败: " + e.getMessage(), e);
                runOnUiThread(() -> {
                    logMessage("磁传感器配置获取失败: " + e.getMessage());
                    magneticConfigFetched = true; // 标记为已处理（即使失败）
                    isFetchingConfig = false;
                    startButton.setEnabled(true);
                    stopButton.setEnabled(false);
                    updateMagneticStatus("配置获取失败");
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String responseData = response.body().string();
                    Log.d("MainActivity", "磁传感器响应数据: " + responseData);
                    
                    JSONObject data = new JSONObject(responseData);

                    if ("success".equals(data.getString("status"))) {
                        // 解析并更新磁传感器配置
                        updateMagneticConfigFromServerForTest(data);
                    } else {
                        throw new IOException("服务器返回状态错误: " + data.optString("status", "unknown"));
                    }
                } catch (Exception e) {
                    Log.e("MainActivity", "磁传感器配置解析错误", e);
                    runOnUiThread(() -> {
                        logMessage("磁传感器配置解析错误: " + e.getMessage());
                        magneticConfigFetched = true; // 标记为已处理（即使失败）
                        isFetchingConfig = false;
                        startButton.setEnabled(true);
                        stopButton.setEnabled(false);
                        updateMagneticStatus("配置解析失败");
                    });
                } finally {
                    response.close();
                }
            }
        });
    }

    /**
     * 从服务器获取振动传感器配置（用于测试启动）
     */
    private void fetchVibrationConfigFromServerForTest() {
        Request request = new Request.Builder()
                .url(SERVER_BASE_URL + "vibration/get_sequences")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("MainActivity", "振动传感器配置获取失败: " + e.getMessage(), e);
                runOnUiThread(() -> {
                    logMessage("振动传感器配置获取失败: " + e.getMessage());
                    vibrationConfigFetched = true; // 标记为已处理（即使失败）
                    isFetchingConfig = false;
                    startButton.setEnabled(true);
                    stopButton.setEnabled(false);
                    updateVibrationStatus("配置获取失败");
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String responseData = response.body().string();
                    Log.d("MainActivity", "振动传感器响应数据: " + responseData);
                    
                    JSONArray jsonArray = new JSONArray(responseData);
                    
                    // 解析并更新振动传感器配置
                    updateVibrationConfigFromServerForTest(jsonArray);
                    
                } catch (Exception e) {
                    Log.e("MainActivity", "振动传感器配置解析错误", e);
                    runOnUiThread(() -> {
                        logMessage("振动传感器配置解析错误: " + e.getMessage());
                        vibrationConfigFetched = true; // 标记为已处理（即使失败）
                        isFetchingConfig = false;
                        startButton.setEnabled(true);
                        stopButton.setEnabled(false);
                        updateVibrationStatus("配置解析失败");
                    });
                } finally {
                    response.close();
                }
            }
        });
    }

    /**
     * 更新磁传感器配置到输入框（用于测试启动）
     * 
     * @param data 服务器返回的磁传感器配置JSON对象
     */
    private void updateMagneticConfigFromServerForTest(JSONObject data) {
        runOnUiThread(() -> {
            try {
                // 更新原子时间
                if (data.has("atom_time")) {
                    atomTimeInput.setText(String.valueOf(data.getInt("atom_time")));
                }
                
                // 更新总时长
                if (data.has("total_duration")) {
                    totalDurationInput.setText(String.valueOf(data.getInt("total_duration")));
                }
                
                // 更新任务1序列
                if (data.has("task1")) {
                    JSONArray task1Array = data.getJSONArray("task1");
                    String task1Str = convertJsonArrayToString(task1Array);
                    task1Input.setText(task1Str);
                }
                
                // 更新任务2序列
                if (data.has("task2")) {
                    JSONArray task2Array = data.getJSONArray("task2");
                    String task2Str = convertJsonArrayToString(task2Array);
                    task2Input.setText(task2Str);
                }
                
                // 更新任务顺序
                if (data.has("task_seq")) {
                    JSONArray taskSeqArray = data.getJSONArray("task_seq");
                    String taskSeqStr = convertJsonArrayToString(taskSeqArray);
                    taskSeqInput.setText(taskSeqStr);
                }
                
                logMessage("磁传感器配置已更新");
                magneticConfigFetched = true;
                checkConfigFetchedAndStartTest();
                
            } catch (JSONException e) {
                logMessage("磁传感器配置更新失败: " + e.getMessage());
                magneticConfigFetched = true; // 标记为已处理（即使失败）
                isFetchingConfig = false;
                startButton.setEnabled(true);
                stopButton.setEnabled(false);
                updateMagneticStatus("配置更新失败");
            }
        });
    }
    
    /**
     * 更新磁传感器配置到输入框（保留原方法用于手动获取配置）
     * 
     * 功能：
     * 1. 解析服务器返回的磁传感器配置JSON数据
     * 2. 更新所有磁传感器相关的输入框
     * 3. 提供用户反馈
     * 
     * @param data 服务器返回的磁传感器配置JSON对象
     */
    private void updateMagneticConfigFromServer(JSONObject data) {
        runOnUiThread(() -> {
            try {
                // 更新原子时间
                if (data.has("atom_time")) {
                    atomTimeInput.setText(String.valueOf(data.getInt("atom_time")));
                }
                
                // 更新总时长
                if (data.has("total_duration")) {
                    totalDurationInput.setText(String.valueOf(data.getInt("total_duration")));
                }
                
                // 更新任务1序列
                if (data.has("task1")) {
                    JSONArray task1Array = data.getJSONArray("task1");
                    String task1Str = convertJsonArrayToString(task1Array);
                    task1Input.setText(task1Str);
                }
                
                // 更新任务2序列
                if (data.has("task2")) {
                    JSONArray task2Array = data.getJSONArray("task2");
                    String task2Str = convertJsonArrayToString(task2Array);
                    task2Input.setText(task2Str);
                }
                
                // 更新任务顺序
                if (data.has("task_seq")) {
                    JSONArray taskSeqArray = data.getJSONArray("task_seq");
                    String taskSeqStr = convertJsonArrayToString(taskSeqArray);
                    taskSeqInput.setText(taskSeqStr);
                }
                
                logMessage("磁传感器配置已更新");
                resetFetchConfigButton();
                
            } catch (JSONException e) {
                logMessage("磁传感器配置更新失败: " + e.getMessage());
                resetFetchConfigButton();
            }
        });
    }

    /**
     * 更新振动传感器配置到输入框（用于测试启动）
     * 
     * @param jsonArray 服务器返回的振动传感器配置JSON数组
     */
    private void updateVibrationConfigFromServerForTest(JSONArray jsonArray) {
        runOnUiThread(() -> {
            try {
                String vibrationStr = convertJsonArrayToString(jsonArray);
                vibrationSeqInput.setText(vibrationStr);
                logMessage("振动传感器配置已更新");
                vibrationConfigFetched = true;
                checkConfigFetchedAndStartTest();
                
            } catch (Exception e) {
                logMessage("振动传感器配置更新失败: " + e.getMessage());
                vibrationConfigFetched = true; // 标记为已处理（即使失败）
                isFetchingConfig = false;
                startButton.setEnabled(true);
                stopButton.setEnabled(false);
                updateVibrationStatus("配置更新失败");
            }
        });
    }
    
    /**
     * 更新振动传感器配置到输入框（保留原方法用于手动获取配置）
     * 
     * 功能：
     * 1. 解析服务器返回的振动传感器配置JSON数组
     * 2. 更新振动传感器相关输入框
     * 3. 提供用户反馈
     * 
     * @param jsonArray 服务器返回的振动传感器配置JSON数组
     */
    private void updateVibrationConfigFromServer(JSONArray jsonArray) {
        runOnUiThread(() -> {
            try {
                String vibrationStr = convertJsonArrayToString(jsonArray);
                vibrationSeqInput.setText(vibrationStr);
                logMessage("振动传感器配置已更新");
                resetFetchConfigButton();
                
            } catch (Exception e) {
                logMessage("振动传感器配置更新失败: " + e.getMessage());
                resetFetchConfigButton();
            }
        });
    }

    /**
     * 将JSON数组转换为逗号分隔的字符串
     * 
     * 功能：
     * 将服务器返回的JSON数组转换为输入框需要的逗号分隔格式
     * 
     * @param jsonArray 要转换的JSON数组
     * @return 逗号分隔的字符串
     * @throws JSONException JSON解析异常
     */
    private String convertJsonArrayToString(JSONArray jsonArray) throws JSONException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < jsonArray.length(); i++) {
            if (i > 0) sb.append(",");
            sb.append(jsonArray.getInt(i));
        }
        return sb.toString();
    }

    /**
     * 重置获取配置按钮状态
     * 
     * 功能：
     * 在配置获取完成后重置按钮状态，允许重新获取
     */
    private void resetFetchConfigButton() {
        runOnUiThread(() -> {
            fetchConfigBtn.setEnabled(true);
            fetchConfigBtn.setText("从服务器获取配置");
        });
    }
    
    // ================== 图片下载和显示功能 ==================
    
    /**
     * 下载并显示磁传感器图表
     * 
     * 功能：
     * 1. 从服务器下载最新的磁传感器数据图表
     * 2. 将图片显示在magneticPlotView中
     * 3. 处理下载过程中的错误
     * 4. 更新状态显示
     */
    public void downloadMagneticPlot() {
        new Thread(() -> {
            try {
                Request request = new Request.Builder()
                        .url(SERVER_BASE_URL + "magnetic/plot_latest")
                        .build();
                
                try (Response response = client.newCall(request).execute()) {
                    if (response.isSuccessful() && response.body() != null) {
                        // 将响应流转换为Bitmap
                        Bitmap bitmap = BitmapFactory.decodeStream(response.body().byteStream());
                        
                        runOnUiThread(() -> {
                            if (bitmap != null) {
                                magneticPlotView.setImageBitmap(bitmap);
                                updateMagneticStatus("磁传感器图表已生成");
                                logMessage("磁传感器图表加载成功");
                            } else {
                                updateMagneticStatus("磁传感器图表解析失败");
                                logMessage("磁传感器图表解析失败");
                            }
                        });
                    } else {
                        runOnUiThread(() -> {
                            updateMagneticStatus("磁传感器图表下载失败");
                            logMessage("磁传感器图表下载失败: " + response.code());
                        });
                    }
                }
            } catch (Exception e) {
                Log.e("MainActivity", "磁传感器图表下载失败: " + e.getMessage(), e);
                runOnUiThread(() -> {
                    updateMagneticStatus("磁传感器图表下载失败");
                    logMessage("磁传感器图表下载失败: " + e.getMessage());
                });
            }
        }).start();
    }
    
    /**
     * 下载并显示振动传感器图表
     * 
     * 功能：
     * 1. 从服务器下载最新的振动传感器数据图表
     * 2. 将图片显示在vibrationPlotView中
     * 3. 处理下载过程中的错误
     * 4. 更新状态显示
     */
    public void downloadVibrationPlot() {
        new Thread(() -> {
            try {
                Request request = new Request.Builder()
                        .url(SERVER_BASE_URL + "vibration/plot_latest")
                        .build();
                
                try (Response response = client.newCall(request).execute()) {
                    if (response.isSuccessful() && response.body() != null) {
                        // 将响应流转换为Bitmap
                        Bitmap bitmap = BitmapFactory.decodeStream(response.body().byteStream());
                        
                        runOnUiThread(() -> {
                            if (bitmap != null) {
                                vibrationPlotView.setImageBitmap(bitmap);
                                updateVibrationStatus("振动传感器图表已生成");
                                logMessage("振动传感器图表加载成功");
                            } else {
                                updateVibrationStatus("振动传感器图表解析失败");
                                logMessage("振动传感器图表解析失败");
                            }
                        });
                    } else {
                        runOnUiThread(() -> {
                            updateVibrationStatus("振动传感器图表下载失败");
                            logMessage("振动传感器图表下载失败: " + response.code());
                        });
                    }
                }
            } catch (Exception e) {
                Log.e("MainActivity", "振动传感器图表下载失败: " + e.getMessage(), e);
                runOnUiThread(() -> {
                    updateVibrationStatus("振动传感器图表下载失败");
                    logMessage("振动传感器图表下载失败: " + e.getMessage());
                });
            }
        }).start();
    }
    
    /**
     * 下载并显示所有图表
     * 
     * 功能：
     * 同时下载磁传感器和振动传感器的图表
     */
    public void downloadAllPlots() {
        downloadMagneticPlot();
        downloadVibrationPlot();
    }
}