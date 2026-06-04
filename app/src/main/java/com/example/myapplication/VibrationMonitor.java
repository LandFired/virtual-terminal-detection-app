package com.example.myapplication;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 振动传感器监控类
 * 
 * 功能描述：
 * 1. 加速度传感器数据采集和监听
 * 2. 实时计算采样率
 * 3. 数据记录和CSV文件保存
 * 4. 数据格式化和显示
 * 
 * 使用场景：
 * - 振动传感器测试时的数据采集
 * - 加速度数据实时显示
 * - 数据文件导出和上传
 */
public class VibrationMonitor implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private boolean isRunning;
    private Context context;
    
    // 文件记录相关
    private File outputFile;
    private FileWriter fileWriter;
    
    // 当前振动状态，0表示无振动，1表示有振动
    private int currentVibrationState = 0;
    
    // 当前测试轮次编号
    private int testRound = 1;
    
    // 记录开始时间
    private long recordingStartTime;
    
    // 上次传感器时间戳，用于计算采样率
    private long lastSensorTimestamp = 0;
    
    // 当前采样率（Hz）
    private float currentSamplingRate = 0;
    
    // 采样率历史记录列表，用于计算平均采样率
    private List<Float> samplingRates = new ArrayList<>();
    
    // 采样率计算窗口大小，用于滑动平均计算
    private static final int SAMPLE_RATE_WINDOW = 10;
    
    // 数据更新监听器
    private OnDataUpdateListener dataListener;
    
    // 采样率更新监听器
    private OnSamplingRateListener rateListener;

    /**
     * 数据更新监听器接口
     */
    public interface OnDataUpdateListener {
        void onDataUpdate(float x, float y, float z);
    }

    /**
     * 采样率更新监听器接口
     */
    public interface OnSamplingRateListener {
        void onSamplingRateUpdate(float rate);
    }

    /**
     * 传感器数据内部类
     */
    public static class SensorData {
        public long timestamp;        // 数据采集时间戳（毫秒）
        public float x;               // X轴加速度值
        public float y;               // Y轴加速度值
        public float z;               // Z轴加速度值
        public int vibrationState;    // 振动状态：0=无振动，1=有振动
        public int round;             // 测试轮次编号

        public SensorData(long timestamp, float x, float y, float z, int vibrationState, int round) {
            this.timestamp = timestamp;
            this.x = x;
            this.y = y;
            this.z = z;
            this.vibrationState = vibrationState;
            this.round = round;
        }
    }

    /**
     * 构造函数
     * 
     * @param context 应用上下文
     */
    public VibrationMonitor(Context context) {
        this.context = context;
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        isRunning = false;
    }

    /**
     * 设置数据更新监听器
     */
    public void setOnDataUpdateListener(OnDataUpdateListener listener) {
        this.dataListener = listener;
    }

    /**
     * 设置采样率更新监听器
     */
    public void setOnSamplingRateListener(OnSamplingRateListener listener) {
        this.rateListener = listener;
    }

    /**
     * 初始化输出文件
     */
    public void initOutputFile() {
        try {
            String fileName = "vibration_data_" + System.currentTimeMillis() + ".csv";
            outputFile = new File(context.getExternalFilesDir(null), fileName);
            fileWriter = new FileWriter(outputFile);
            fileWriter.write("时间戳,X轴,Y轴,Z轴,震动状态,测试轮次\n"); // CSV头部
            fileWriter.flush();
        } catch (IOException e) {
            // 静默处理错误，避免在logcat中输出
            // e.printStackTrace();
        }
    }

    /**
     * 开始记录传感器数据
     */
    public void startRecording() {
        if (!isRunning && accelerometer != null) {
            recordingStartTime = System.currentTimeMillis();
            initOutputFile();
            
            lastSensorTimestamp = 0;
            samplingRates.clear();
            
            // 注册加速度传感器监听器，使用最快更新频率
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_FASTEST);
            isRunning = true;
        }
    }

    /**
     * 停止记录传感器数据
     */
    public void stopRecording() {
        if (isRunning) {
            try {
                if (fileWriter != null) {
                    fileWriter.flush();
                    fileWriter.close();
                }
            } catch (IOException e) {
                // 静默处理错误，避免在logcat中输出
                // e.printStackTrace();
            }
            sensorManager.unregisterListener(this);
            isRunning = false;
        }
    }

    /**
     * 完全停止监控
     */
    public void stop() {
        stopRecording();
    }

    /**
     * 设置当前振动状态
     * 
     * @param state 振动状态（0=无振动，1=有振动）
     */
    public void setVibrationState(int state) {
        this.currentVibrationState = state;
    }

    /**
     * 设置当前测试轮次
     * 
     * @param round 测试轮次编号
     */
    public void setTestRound(int round) {
        this.testRound = round;
    }

    /**
     * 获取输出CSV文件
     * 
     * @return CSV文件对象，如果文件不存在则返回null
     */
    public File getOutputCsvFile() {
        try {
            if (fileWriter != null) {
                fileWriter.flush();
            }
        } catch (IOException e) {
            // 静默处理错误，避免在logcat中输出
            // e.printStackTrace();
        }
        return outputFile;
    }

    /**
     * 获取传感器数据列表（保留用于兼容性，但数据已实时写入文件）
     * 
     * @return 空列表（数据已实时写入文件，不再存储在内存中）
     */
    public List<SensorData> getSensorDataList() {
        return new ArrayList<>();
    }

    /**
     * 清空数据（保留用于兼容性）
     */
    public void clearData() {
        lastSensorTimestamp = 0;
        samplingRates.clear();
    }

    /**
     * 获取当前采样率
     * 
     * @return 当前采样率（Hz）
     */
    public float getCurrentSamplingRate() {
        return calculateAverageSamplingRate();
    }

    /**
     * 计算平均采样率
     */
    private float calculateAverageSamplingRate() {
        if (samplingRates.isEmpty()) return 0;
        float sum = 0;
        for (float rate : samplingRates) {
            sum += rate;
        }
        return sum / samplingRates.size();
    }

    /**
     * 获取平均采样率
     * 
     * @return 平均采样率（Hz）
     */
    public float getAverageSamplingRate() {
        return calculateAverageSamplingRate();
    }

    /**
     * 写入数据到CSV文件（实时写入）
     * 
     * @param timestamp 时间戳（毫秒）
     * @param x X轴加速度值
     * @param y Y轴加速度值
     * @param z Z轴加速度值
     * @param vibrationState 振动状态
     * @param round 测试轮次
     */
    private void writeToCsv(long timestamp, float x, float y, float z, int vibrationState, int round) {
        try {
            if (fileWriter != null && isRunning) {
                String line = String.format(Locale.US, "%d,%.3f,%.3f,%.3f,%d,%d\n",
                        timestamp, x, y, z, vibrationState, round);
                fileWriter.write(line);
            }
        } catch (IOException e) {
            // 静默处理错误，避免在logcat中输出
            // e.printStackTrace();
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        // 只处理加速度传感器数据
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            long now = event.timestamp;        // 当前时间戳（纳秒）
            float x = event.values[0];         // X轴加速度值
            float y = event.values[1];         // Y轴加速度值
            float z = event.values[2];         // Z轴加速度值

            // 计算实时采样率
            if (lastSensorTimestamp != 0) {
                float intervalNs = now - lastSensorTimestamp;  // 时间间隔（纳秒）
                if (intervalNs > 0) {
                    // 计算采样率：1秒 = 1,000,000,000纳秒
                    currentSamplingRate = 1_000_000_000f / intervalNs;
                    
                    // 维护采样率滑动窗口
                    if (samplingRates.size() >= SAMPLE_RATE_WINDOW) {
                        samplingRates.remove(0);  // 移除最旧的采样率
                    }
                    samplingRates.add(currentSamplingRate);  // 添加新的采样率
                    
                    // 通知采样率监听器
                    if (rateListener != null) {
                        rateListener.onSamplingRateUpdate(calculateAverageSamplingRate());
                    }
                }
            }
            lastSensorTimestamp = now;  // 更新上次时间戳

            // 通知数据更新监听器
            if (dataListener != null) {
                dataListener.onDataUpdate(x, y, z);
            }

            // 实时写入数据到CSV文件
            if (isRunning) {
                long timestamp = System.currentTimeMillis();  // 系统时间戳（毫秒）
                writeToCsv(timestamp, x, y, z, currentVibrationState, testRound);
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // 精度变化处理（当前不需要实现）
    }
}
