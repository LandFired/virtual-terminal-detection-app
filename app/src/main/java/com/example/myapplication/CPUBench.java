package com.example.myapplication;

import android.os.Handler;
import android.os.Looper;
import java.util.List;

/**
 * CPU性能测试类
 * 用于执行CPU密集型计算任务并记录性能数据
 * 支持多线程测试和多种运算类型
 */
public class CPUBench {
    private Handler handler;                  // 用于主线程通信的Handler
    private boolean isRunning;               // 测试运行状态标志
    private MagnetometerMonitor magnetometer; // 磁力计监测器引用
    private List<Integer> task1;             // 任务1序列
    private List<Integer> task2;             // 任务2序列
    private List<Integer> taskSeq;           // 任务执行顺序
    private int atomTime;                    // 原子任务执行时间间隔
    private int totalDuration;               // 总测试持续时间
    private long startTime;                  // 测试开始时间
    private OnThreadCountListener threadCountListener; // 线程数更新监听器

    // 定义测试完成监听器接口
    public interface OnTestFinishedListener {
        void onTestFinished();
    }

    private OnTestFinishedListener testFinishedListener;

    // 设置测试完成监听器
    public void setOnTestFinishedListener(OnTestFinishedListener listener) {
        this.testFinishedListener = listener;
    }

    /**
     * 线程数更新监听器接口
     * 用于通知UI层线程数量
     */
    public interface OnThreadCountListener {
        void onThreadCountUpdate(int count);
    }

    public CPUBench() {
        handler = new Handler(Looper.getMainLooper());
        isRunning = false;
    }


    public void setOnThreadCountListener(OnThreadCountListener listener) {
        this.threadCountListener = listener;
    }

    public void setMagnetometer(MagnetometerMonitor magnetometer) {
        this.magnetometer = magnetometer;
    }

    /**
     * 获取总测试持续时间
     * @return 总测试持续时间（毫秒）
     */
    public int getTotalDuration() {
        return totalDuration;
    }

    /**
     * 执行不同类型的CPU密集型操作
     * 持续执行指定操作直到达到atomTime时间
     * @param op 操作类型：
     *           0-加法, 1-减法, 2-乘法, 3-除法, 4-开方, 5-休眠
     */
    private void performOperation(int op) {
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < atomTime) {
            switch (op) {
                case 0: // 休眠20ms
                    try { Thread.sleep(20); } catch (InterruptedException e) {}
                    return; // 休眠后直接返回
                case 1: // 极致CPU占用计算
                    long start = System.currentTimeMillis();
                    double[] results = new double[8];

                    while (System.currentTimeMillis() - start < 20) {
                        // 八重复杂计算循环
                        for (int outer = 0; outer < 5; outer++) {
                            // 第一层：三角函数混合
                            for (int i = 1; i < 40; i++) {
                                double x = i * 0.025;
                                results[0] += Math.sin(x * Math.PI) * Math.cos(x * Math.E);
                                results[1] += Math.tan(x) * Math.atan(x);
                            }

                            // 第二层：指数对数混合
                            for (int i = 1; i < 35; i++) {
                                double y = i * 0.03;
                                results[2] += Math.exp(y) * Math.log(y + 1);
                                results[3] += Math.pow(y, 1.5) * Math.log10(y + 0.5);
                            }

                            // 第三层：多重数学函数
                            for (int i = 1; i < 30; i++) {
                                double z = i * 0.04;
                                results[4] += Math.sinh(z) * Math.cosh(z);
                                results[5] += Math.hypot(z, z + 1) * Math.atan2(z, z + 1);
                            }

                            // 第四层：复杂数值计算
                            for (int i = 1; i < 25; i++) {
                                double w = i * 0.05;
                                results[6] += (Math.sin(w) + Math.cos(w)) / (Math.tan(w) + 0.001);
                                results[7] += Math.sqrt(Math.abs(w)) * Math.cbrt(Math.abs(w));
                            }

                            // 第五层：防止数值溢出
                            for (int i = 0; i < 8; i++) {
                                if (Math.abs(results[i]) > 1e8) {
                                    results[i] *= 0.1;
                                }
                            }
                        }
                    }

                    // 最终计算确保不被优化
                    double sum = 0;
                    for (double res : results) {
                        sum += res;
                    }
                    if (sum > 1e50) {
                        // 极不可能发生，只是为了防止优化
                        Thread.yield();
                    }
                    return;
                case 2: // 整数运算
                    long result = 1L;

                    // 执行整数运算计算，持续20ms
                    long intStartTime = System.currentTimeMillis();
                    while (System.currentTimeMillis() - intStartTime < 20) {
                        for (long j = 0L; j < 1000L; j++) {
                            result += j / 256L;
                            result *= j % 3L + 1L;
                            result /= j % 2L + 1L;
                        }
                    }
                    return; // 执行完20ms后直接返回
                case 3: // 除法运算
                    double t4 = Math.PI / Math.E;
                    break;
                case 4: // 开方运算
                    double t5 = Math.sqrt(Math.PI);
                    break;
                case 5: // 休眠操作
                    try { Thread.sleep(atomTime); } catch (InterruptedException e) {}
                    return; // 休眠后直接返回
                default: // 默认操作：平方运算
                    double t6 = Math.PI * Math.PI;
            }
        }
    }

    /**
     * 开始CPU性能测试
     * 
     * 详细执行流程：
     * 1. 初始化测试参数
     *    - 保存任务序列和配置参数
     *    - 记录测试开始时间戳
     *    - 设置测试运行状态标志
     * 
     * 2. 获取CPU核心数
     *    - 使用Runtime.getRuntime().availableProcessors()获取可用处理器核心数
     *    - 通知UI层显示线程数量
     * 
     * 3. 创建多线程测试环境
     *    - 为每个CPU核心创建一个独立的测试线程
     *    - 实现真正的多核并行测试
     *    - 每个线程独立执行相同的任务序列
     * 
     * 4. 任务序列执行循环
     *    - 外层循环：检查测试状态和总持续时间
     *    - 中层循环：按taskSeq顺序执行任务
     *    - 内层循环：执行每个任务的所有原子操作
     * 
     * 5. 任务选择和执行
     *    - 根据taskIndex选择task1或task2
     *    - 按顺序执行任务中的所有原子操作
     *    - 每个原子操作持续atomTime毫秒
     * 
     * 6. 进度更新和同步
     *    - 实时更新测试进度到UI层
     *    - 确保原子任务时间精确控制
     *    - 支持测试中途停止
     * 
     * 7. 测试完成处理
     *    - 使用Handler.postDelayed()在指定时间后停止测试
     *    - 通知测试完成监听器
     *    - 清理测试状态
     * 
     * @param task1 任务1序列（CPU密集型操作类型数组）
     * @param task2 任务2序列（CPU密集型操作类型数组）
     * @param taskSeq 任务执行顺序序列（决定执行task1还是task2）
     * @param atomTime 原子任务时间间隔(毫秒)
     * @param totalDuration 总测试持续时间(毫秒)
     */
    public void startTest(List<Integer> task1, List<Integer> task2,
                          List<Integer> taskSeq, int atomTime, int totalDuration) {
        // ================== 步骤1: 初始化测试参数 ==================
        this.task1 = task1;                    // 保存任务1序列
        this.task2 = task2;                    // 保存任务2序列
        this.taskSeq = taskSeq;                // 保存任务执行顺序
        this.atomTime = atomTime;              // 保存原子任务时间间隔
        this.totalDuration = totalDuration;    // 保存总测试持续时间
        this.startTime = System.currentTimeMillis();  // 记录测试开始时间戳
        this.isRunning = true;                 // 设置测试运行状态标志

        // ================== 步骤2: 获取CPU核心数 ==================
        int coreCount = Runtime.getRuntime().availableProcessors();  // 获取可用处理器核心数
        
        // ================== 步骤2: 通知UI层线程数量 ==================
        if (threadCountListener != null) {
            handler.post(() -> threadCountListener.onThreadCountUpdate(coreCount));
        }

        // ================== 步骤3: 创建多线程测试环境 ==================
        for (int t = 0; t < coreCount; t++) {
            new Thread(() -> {
                // ================== 步骤4: 任务序列执行循环 ==================
                while (isRunning && (System.currentTimeMillis() - startTime) < totalDuration) {
                    // ================== 步骤4: 按顺序执行任务序列 ==================
                    for (int taskIndex : taskSeq) {
                        if (!isRunning) break;  // 检查测试状态，支持中途停止

                        // ================== 步骤5: 任务选择 ==================
                        List<Integer> currentTask = (taskIndex == 1) ? task1 : task2;

                        // ================== 步骤5: 执行当前任务的所有原子任务 ==================
                        for (int op : currentTask) {
                            if (!isRunning) break;  // 检查测试状态，支持中途停止

                            // ================== 步骤6: 记录操作开始时间 ==================
                            long opStart = System.currentTimeMillis();

                            // ================== 步骤6: 执行CPU操作 ==================
                            performOperation(op);

                            // ================== 步骤6: 更新进度 ==================

                            // ================== 步骤6: 等待直到达到原子任务时间 ==================
                            long elapsed = System.currentTimeMillis() - opStart;
                            long sleepTime = atomTime - elapsed;
                            if (sleepTime > 0) {
                                try {
                                    Thread.sleep(sleepTime);  // 精确控制原子任务时间
                                } catch (InterruptedException e) {
                                    // 线程被中断，退出测试
                                }
                            }
                        }
                    }
                }
            }).start();  // 启动测试线程
        }

        // ================== 步骤7: 测试完成处理 ==================
        handler.postDelayed(() -> {
            isRunning = false;  // 停止所有测试线程
            if (testFinishedListener != null) {
                 testFinishedListener.onTestFinished();  // 通知测试完成
            }
            }, totalDuration);  // 在指定时间后执行
    }
    /*
     * 停止CPU测试
     * 设置运行标志为false，所有测试线程将自动退出
     */

    public void stopTest() {
        isRunning = false;
    }
}