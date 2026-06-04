package com.example.myapplication;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;

public class MagnetometerMonitor implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor magnetometer;
    private boolean isRunning;
    private String lastReading;
    private OnDataUpdateListener dataListener;
    private OnSamplingRateListener rateListener;
    private long recordingStartTime;

    // 采样率计算相关
    private long lastTimestamp = 0;
    private float currentSamplingRate = 0;
    private List<Float> samplingRates = new ArrayList<>();
    private static final int SAMPLE_WINDOW_SIZE = 10; // 采样率计算窗口大小

    // 文件记录相关
    private File outputFile;
    private FileWriter fileWriter;
    private SimpleDateFormat dateFormat;
    private Context context;

    public interface OnDataUpdateListener {
        void onDataUpdate(String data);
    }

    public interface OnSamplingRateListener {
        void onSamplingRateUpdate(float rate);
    }

    public MagnetometerMonitor(Context context) {
        this.context = context;
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        isRunning = false;
        lastReading = "未初始化";
        dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault());
    }

    public void setOnDataUpdateListener(OnDataUpdateListener listener) {
        this.dataListener = listener;
    }

    public void setOnSamplingRateListener(OnSamplingRateListener listener) {
        this.rateListener = listener;
    }

    public void initOutputFile() {
        try {
            String fileName = "mag_data_" + System.currentTimeMillis() + ".csv";
            outputFile = new File(context.getExternalFilesDir(null), fileName);
            fileWriter = new FileWriter(outputFile);
            fileWriter.write("timestamp,x,y,z\n"); // CSV头部
            fileWriter.flush();
        } catch (IOException e) {
            // 静默处理错误，避免在logcat中输出
            // e.printStackTrace();
        }
    }

    public void startRecording() {
        if (!isRunning && magnetometer != null) {
            recordingStartTime = System.currentTimeMillis();
            initOutputFile();
            sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_FASTEST);
            isRunning = true;

            // 重置采样率计算
            lastTimestamp = 0;
            currentSamplingRate = 0;
            samplingRates.clear();
        }
    }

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
            isRunning = false;
        }
    }

    public void stop() {
        stopRecording();
        sensorManager.unregisterListener(this);
    }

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

    public String getLastReading() {
        return lastReading;
    }

    public float getCurrentSamplingRate() {
        return calculateAverageSamplingRate();
    }

    public float getAverageSamplingRate() {
        return calculateAverageSamplingRate();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            long now = event.timestamp; // 纳秒时间戳
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            long relativeTimestamp = System.currentTimeMillis() - recordingStartTime;

            // 更新显示数据
            lastReading = String.format(Locale.getDefault(),
                    "X: %.2f, Y: %.2f, Z: %.2f μT", x, y, z);

            // 通知数据监听器
            if (dataListener != null) {
                dataListener.onDataUpdate(lastReading);
            }

            // 计算采样率
            if (lastTimestamp != 0) {
                float intervalNs = now - lastTimestamp;
                if (intervalNs > 0) {
                    currentSamplingRate = 1_000_000_000.0f / intervalNs; // 转换为Hz

                    // 保存到滑动窗口
                    if (samplingRates.size() >= SAMPLE_WINDOW_SIZE) {
                        samplingRates.remove(0);
                    }
                    samplingRates.add(currentSamplingRate);

                    // 通知采样率监听器
                    if (rateListener != null) {
                        rateListener.onSamplingRateUpdate(calculateAverageSamplingRate());
                    }
                }
            }
            lastTimestamp = now;

            // 写入CSV文件
            writeToCsv(relativeTimestamp, x, y, z);
        }
    }

    private float calculateAverageSamplingRate() {
        if (samplingRates.isEmpty()) return 0;
        float sum = 0;
        for (float rate : samplingRates) {
            sum += rate;
        }
        return sum / samplingRates.size();
    }

    private void writeToCsv(long timestamp, float x, float y, float z) {
        try {
            if (fileWriter != null && isRunning) {
                String line = String.format(Locale.US,
                        "%d,%.2f,%.2f,%.2f\n", timestamp, x, y, z);
                fileWriter.write(line);
            }
        } catch (IOException e) {
            // 静默处理错误，避免在logcat中输出
            // e.printStackTrace();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // 不需要实现
    }
}