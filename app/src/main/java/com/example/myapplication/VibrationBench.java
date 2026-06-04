package com.example.myapplication;

import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.os.VibrationEffect;

/**
 * 振动传感器测试类
 * 
 * 功能描述：
 * 1. 执行振动序列测试
 * 2. 控制振动器执行振动任务
 * 3. 进度更新和状态回调
 * 4. 测试完成通知
 * 
 * 使用场景：
 * - 振动传感器测试流程控制
 * - 振动任务序列执行
 * - 振动器状态管理
 */
public class VibrationBench {
    private Handler handler;                    // 用于主线程通信的Handler
    private boolean isRunning;                 // 测试运行状态标志
    private VibrationMonitor vibrationMonitor; // 振动监测器引用
    private Vibrator vibrator;                 // 振动器服务
    private int[] taskSequence;                // 振动任务序列数组
    private Thread testThread;                 // 测试线程
    
    // 进度更新监听器接口
    public interface OnProgressUpdateListener {
        void onProgressUpdate(int current, int total);
    }
    
    // 状态更新监听器接口
    public interface OnStatusUpdateListener {
        void onStatusUpdate(String status);
    }
    
    // 测试完成监听器接口
    public interface OnTestFinishedListener {
        void onTestFinished();
    }
    
    private OnProgressUpdateListener progressListener;
    private OnStatusUpdateListener statusListener;
    private OnTestFinishedListener finishedListener;

    /**
     * 构造函数
     * 
     * @param context 应用上下文
     */
    public VibrationBench(Context context) {
        handler = new Handler(Looper.getMainLooper());
        isRunning = false;
        vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
    }

    /**
     * 设置振动监测器
     */
    public void setVibrationMonitor(VibrationMonitor monitor) {
        this.vibrationMonitor = monitor;
    }

    /**
     * 设置进度更新监听器
     */
    public void setOnProgressUpdateListener(OnProgressUpdateListener listener) {
        this.progressListener = listener;
    }

    /**
     * 设置状态更新监听器
     */
    public void setOnStatusUpdateListener(OnStatusUpdateListener listener) {
        this.statusListener = listener;
    }

    /**
     * 设置测试完成监听器
     */
    public void setOnTestFinishedListener(OnTestFinishedListener listener) {
        this.finishedListener = listener;
    }

    /**
     * 开始振动序列测试
     * 
     * 详细执行流程：
     * 1. 创建测试线程，避免阻塞主线程
     * 2. 遍历振动序列，按顺序执行每个振动任务
     * 3. 执行振动任务或等待任务
     * 4. 更新UI状态和进度
     * 5. 控制振动器执行振动效果
     * 6. 测试完成后调用完成监听器
     * 
     * @param sequence 振动任务序列（0=无振动，1=有振动）
     */
    public void startTest(int[] sequence) {
        if (isRunning) {
            return;
        }
        
        this.taskSequence = sequence;
        isRunning = true;
        
        // 创建测试线程
        testThread = new Thread(() -> {
            // 遍历振动序列
            for (int i = 0; i < taskSequence.length; i++) {
                // 检查测试状态，支持中途停止
                if (!isRunning) {
                    break;
                }

                final int currentIndex = i;
                int currentTask = taskSequence[i];  // 获取当前任务值（0或1）

                // 更新进度
                if (progressListener != null) {
                    handler.post(() -> {
                        progressListener.onProgressUpdate(currentIndex + 1, taskSequence.length);
                    });
                }

                if (currentTask == 1) {
                    // 执行振动任务
                    if (statusListener != null) {
                        handler.post(() -> {
                            statusListener.onStatusUpdate("执行震动 (任务 " + (currentIndex + 1) + "/" + taskSequence.length + ")");
                        });
                    }
                    
                    // 设置振动状态为1（有振动）
                    if (vibrationMonitor != null) {
                        vibrationMonitor.setVibrationState(1);
                    }
                    
                    // 控制振动器
                    if (vibrator != null) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            // Android 8.0+ 使用新的VibrationEffect API
                            vibrator.vibrate(VibrationEffect.createOneShot(320, 255));
                        } else {
                            // Android 8.0- 使用传统vibrate方法
                            vibrator.vibrate(320);
                        }
                    }
                } else {
                    // 执行等待任务
                    if (statusListener != null) {
                        handler.post(() -> {
                            statusListener.onStatusUpdate("等待中 (任务 " + (currentIndex + 1) + "/" + taskSequence.length + ")");
                        });
                    }
                    
                    // 设置振动状态为0（无振动）
                    if (vibrationMonitor != null) {
                        vibrationMonitor.setVibrationState(0);
                    }
                }

                try {
                    Thread.sleep(320);  // 每个任务持续320毫秒
                } catch (InterruptedException e) {
                    break;  // 支持线程中断，可以中途停止测试
                }
            }

            // 测试完成处理
            isRunning = false;
            handler.post(() -> {
                if (finishedListener != null) {
                    finishedListener.onTestFinished();
                }
            });
        });
        testThread.start();  // 启动测试线程
    }

    /**
     * 停止振动测试
     * 
     * 功能：
     * 1. 设置测试状态为停止
     * 2. 中断测试线程
     * 3. 停止振动器
     * 4. 重置振动状态
     */
    public void stopTest() {
        if (!isRunning) {
            return;
        }
        
        isRunning = false;
        
        // 中断测试线程
        if (testThread != null && testThread.isAlive()) {
            testThread.interrupt();
        }
        
        // 停止振动器
        if (vibrator != null) {
            vibrator.cancel();
        }
        
        // 重置振动状态
        if (vibrationMonitor != null) {
            vibrationMonitor.setVibrationState(0);
        }
    }

    /**
     * 获取测试运行状态
     * 
     * @return true表示测试正在运行，false表示测试已停止
     */
    public boolean isRunning() {
        return isRunning;
    }
}
