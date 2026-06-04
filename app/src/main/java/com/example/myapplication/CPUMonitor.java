package com.example.myapplication;

import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
public class CPUMonitor {
    private boolean isMonitoring = false;  // 监控状态标志
    private Handler handler = new Handler(Looper.getMainLooper());  // 主线程Handler，用于UI更新
    private double cpuUsage;  // 存储当前CPU使用率

    /**
     * 开始CPU使用率监控
     * 如果监控未启动，则启动监控
     */
    public void startMonitoring() {
        if (!isMonitoring) {
            isMonitoring = true;
            startCPUUsageCalculation();
        }
    }

    /**
     * 停止CPU使用率监控
     */
    public void stopMonitoring() {
        isMonitoring = false;
    }

    /**
     * 获取当前CPU使用率
     * @return 当前CPU使用率（0-1之间的值）
     */
    public double getCPU() {
        return cpuUsage;
    }
    public interface OnCpuUsageUpdateListener {
        void onCpuUsage(double usage);
    }

    private OnCpuUsageUpdateListener listener;
    public void setOnCpuUsageUpdateListener(OnCpuUsageUpdateListener l) {
        this.listener = l;
    }

    /**
     * 开始CPU使用率计算
     * 通过比较CPU时间和实际时间的差值来计算CPU使用率
     */
    private void startCPUUsageCalculation() {
        // 存储上次采样的时间点
        final long[] lastCpuTime = {Debug.threadCpuTimeNanos()};  // 上次CPU时间
        final long[] lastRealTime = {SystemClock.elapsedRealtimeNanos()};  // 上次实际时间

        // 创建定时任务
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                if (isMonitoring) {
                    // 获取当前时间点
                    long currentCpuTime = Debug.threadCpuTimeNanos();  // 当前CPU时间
                    long currentRealTime = SystemClock.elapsedRealtimeNanos();  // 当前实际时间

                    // 计算时间差
                    long elapsedCpuTime = currentCpuTime - lastCpuTime[0];  // CPU时间差
                    long elapsedRealTime = currentRealTime - lastRealTime[0];  // 实际时间差

                    // 计算CPU使用率（CPU时间/实际时间）
                    if (elapsedRealTime > 0) {
                        cpuUsage = (double) elapsedCpuTime / (double) elapsedRealTime;
                    }
                    if (listener != null) {
                        listener.onCpuUsage(cpuUsage);
                    }//更新显示
                    // 更新上次时间点
                    lastCpuTime[0] = currentCpuTime;
                    lastRealTime[0] = currentRealTime;

                    // 设置下次更新时间（300ms后）
                    handler.postDelayed(this, 300);
                }
            }
        };

        // 立即开始第一次计算
        handler.postDelayed(runnable, 0);
    }
}
