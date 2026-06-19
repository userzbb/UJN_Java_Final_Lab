package com.dsp.service;

import org.springframework.stereotype.Service;
import java.util.*;

/**
 * DSP 核心计算引擎
 * 实现 FFT (Cooley-Tukey)、卷积、FIR 滤波等算法
 */
@Service
public class DspComputeService {

    /**
     * 生成信号数据点
     * @param waveType 波形类型: sine, square, triangle, sawtooth
     * @param frequency 信号频率 Hz
     * @param amplitude 幅度
     * @param phase 相位 (弧度)
     * @param sampleRate 采样率 Hz
     * @param duration 时长 秒
     * @return 信号数据点数组
     */
    public double[] generateSignal(String waveType, double frequency, double amplitude,
                                   double phase, double sampleRate, double duration) {
        int n = (int) (sampleRate * duration);
        double[] signal = new double[n];

        for (int i = 0; i < n; i++) {
            double t = i / sampleRate;
            double arg = 2.0 * Math.PI * frequency * t + phase;

            switch (waveType.toLowerCase()) {
                case "sine" -> signal[i] = amplitude * Math.sin(arg);
                case "square" ->
                    signal[i] = amplitude * (Math.sin(arg) >= 0 ? 1.0 : -1.0);
                case "triangle" ->
                    signal[i] = amplitude * (2.0 / Math.PI * Math.asin(Math.sin(arg)));
                case "sawtooth" ->
                    signal[i] = amplitude * 2.0 * ((t * frequency) % 1.0 - 0.5);
                default -> signal[i] = amplitude * Math.sin(arg);
            }
        }
        return signal;
    }

    /**
     * FFT - Cooley-Tukey 算法 (Radix-2)
     * @param real 输入实部
     * @return {realPart[], imagPart[]}
     */
    public double[][] fft(double[] real) {
        int n = real.length;
        // 确保 n 是 2 的幂
        int paddedSize = 1;
        while (paddedSize < n) paddedSize <<= 1;

        double[] realPart = new double[paddedSize];
        double[] imagPart = new double[paddedSize];
        System.arraycopy(real, 0, realPart, 0, n);

        // 位反转排序
        for (int i = 0; i < paddedSize; i++) {
            int j = Integer.reverse(i) >>> (32 - Integer.numberOfTrailingZeros(paddedSize));
            if (i < j) {
                double tmp = realPart[i];
                realPart[i] = realPart[j];
                realPart[j] = tmp;
            }
        }

        // Cooley-Tukey
        for (int len = 2; len <= paddedSize; len <<= 1) {
            double angle = -2.0 * Math.PI / len;
            double wReal = Math.cos(angle);
            double wImag = Math.sin(angle);

            for (int i = 0; i < paddedSize; i += len) {
                double curReal = 1.0, curImag = 0.0;
                for (int j = 0; j < len / 2; j++) {
                    int idx1 = i + j;
                    int idx2 = i + j + len / 2;

                    double tReal = curReal * realPart[idx2] - curImag * imagPart[idx2];
                    double tImag = curReal * imagPart[idx2] + curImag * realPart[idx2];

                    realPart[idx2] = realPart[idx1] - tReal;
                    imagPart[idx2] = imagPart[idx1] - tImag;
                    realPart[idx1] += tReal;
                    imagPart[idx1] += tImag;

                    double nextReal = curReal * wReal - curImag * wImag;
                    curImag = curReal * wImag + curImag * wReal;
                    curReal = nextReal;
                }
            }
        }

        return new double[][]{realPart, imagPart};
    }

    /**
     * 获取幅度谱
     */
    public double[] getMagnitudeSpectrum(double[] real, double[] imag) {
        int n = real.length;
        double[] mag = new double[n / 2];
        for (int i = 0; i < n / 2; i++) {
            mag[i] = Math.sqrt(real[i] * real[i] + imag[i] * imag[i]);
        }
        return mag;
    }

    /**
     * 获取频率轴 (Hz)
     */
    public double[] getFrequencyAxis(int n, double sampleRate) {
        double[] freq = new double[n / 2];
        for (int i = 0; i < n / 2; i++) {
            freq[i] = i * sampleRate / n;
        }
        return freq;
    }

    /**
     * 卷积运算
     * @param x 输入序列
     * @param h 核序列
     * @return 卷积结果
     */
    public double[] convolution(double[] x, double[] h) {
        int n = x.length + h.length - 1;
        double[] result = new double[n];

        for (int i = 0; i < n; i++) {
            double sum = 0;
            for (int j = 0; j < h.length; j++) {
                int k = i - j;
                if (k >= 0 && k < x.length) {
                    sum += x[k] * h[j];
                }
            }
            result[i] = sum;
        }
        return result;
    }

    /**
     * FIR 低通滤波器设计 - 使用窗函数法
     * @param cutoffFreq 截止频率 (Hz)
     * @param sampleRate 采样率 (Hz)
     * @param taps 滤波器阶数 (奇数)
     * @return FIR系数
     */
    public double[] designFirLowPass(double cutoffFreq, double sampleRate, int taps) {
        if (taps % 2 == 0) taps++; // 确保奇数阶
        double[] h = new double[taps];
        double fc = cutoffFreq / sampleRate; // 归一化截止频率
        int M = taps - 1;
        int center = M / 2;

        for (int n = 0; n < taps; n++) {
            if (n == center) {
                h[n] = 2.0 * fc;
            } else {
                int k = n - center;
                h[n] = Math.sin(2.0 * Math.PI * fc * k) / (Math.PI * k);
                // Hamming 窗
                h[n] *= 0.54 - 0.46 * Math.cos(2.0 * Math.PI * n / M);
            }
        }
        return h;
    }

    /**
     * FIR 高通滤波器设计
     */
    public double[] designFirHighPass(double cutoffFreq, double sampleRate, int taps) {
        double[] lowpass = designFirLowPass(cutoffFreq, sampleRate, taps);
        // 高通 = 全通 - 低通
        int center = taps / 2;
        for (int i = 0; i < taps; i++) {
            lowpass[i] = (i == center ? 1.0 : 0.0) - lowpass[i];
        }
        return lowpass;
    }

    /**
     * FIR 带通滤波器设计
     */
    public double[] designFirBandPass(double lowCutoff, double highCutoff,
                                      double sampleRate, int taps) {
        double[] l1 = designFirLowPass(lowCutoff, sampleRate, taps);
        double[] l2 = designFirLowPass(highCutoff, sampleRate, taps);
        double[] bp = new double[taps];
        for (int i = 0; i < taps; i++) {
            bp[i] = l2[i] - l1[i];
        }
        return bp;
    }

    /**
     * 滤波信号 - 使用时域卷积
     */
    public double[] filterSignal(double[] signal, double[] firCoeffs) {
        return convolution(signal, firCoeffs);
    }
}
