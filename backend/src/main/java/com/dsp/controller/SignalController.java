package com.dsp.controller;

import com.dsp.service.DspComputeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/signal")
public class SignalController {

    private final DspComputeService dspService;

    public SignalController(DspComputeService dspService) {
        this.dspService = dspService;
    }

    /**
     * 生成信号
     */
    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generateSignal(@RequestBody Map<String, Object> params) {
        String waveType = (String) params.getOrDefault("waveType", "sine");
        double frequency = getDouble(params, "frequency", 5.0);
        double amplitude = getDouble(params, "amplitude", 1.0);
        double phase = getDouble(params, "phase", 0.0);
        double sampleRate = getDouble(params, "sampleRate", 500.0);
        double duration = getDouble(params, "duration", 1.0);

        double[] signal = dspService.generateSignal(waveType, frequency, amplitude, phase, sampleRate, duration);

        int n = signal.length;
        double[] timeAxis = new double[n];
        for (int i = 0; i < n; i++) {
            timeAxis[i] = i / sampleRate;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("signal", signal);
        result.put("timeAxis", timeAxis);
        result.put("sampleRate", sampleRate);
        result.put("waveType", waveType);
        result.put("frequency", frequency);
        result.put("amplitude", amplitude);

        return ResponseEntity.ok(result);
    }

    /**
     * FFT 频谱分析
     */
    @PostMapping("/fft")
    public ResponseEntity<Map<String, Object>> fft(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Number> signalList = (List<Number>) params.get("signal");
        double sampleRate = getDouble(params, "sampleRate", 500.0);

        double[] signal = signalList.stream().mapToDouble(Number::doubleValue).toArray();

        double[][] fftResult = dspService.fft(signal);
        double[] mag = dspService.getMagnitudeSpectrum(fftResult[0], fftResult[1]);
        double[] freqAxis = dspService.getFrequencyAxis(fftResult[0].length, sampleRate);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("magnitude", mag);
        result.put("frequencyAxis", freqAxis);
        result.put("nfft", fftResult[0].length);

        return ResponseEntity.ok(result);
    }

    /**
     * FIR 滤波
     */
    @PostMapping("/filter")
    public ResponseEntity<Map<String, Object>> filter(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Number> signalList = (List<Number>) params.get("signal");
        String filterType = (String) params.getOrDefault("filterType", "lowpass");
        double cutoffLow = getDouble(params, "cutoffLow", 50.0);
        double cutoffHigh = getDouble(params, "cutoffHigh", 150.0);
        double sampleRate = getDouble(params, "sampleRate", 500.0);
        int taps = (int) getDouble(params, "taps", 51);

        double[] signal = signalList.stream().mapToDouble(Number::doubleValue).toArray();

        double[] coeffs;
        switch (filterType.toLowerCase()) {
            case "highpass" ->
                coeffs = dspService.designFirHighPass(cutoffLow, sampleRate, taps);
            case "bandpass" ->
                coeffs = dspService.designFirBandPass(cutoffLow, cutoffHigh, sampleRate, taps);
            default ->
                coeffs = dspService.designFirLowPass(cutoffLow, sampleRate, taps);
        }

        double[] filtered = dspService.filterSignal(signal, coeffs);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("filteredSignal", filtered);
        result.put("firCoefficients", coeffs);
        result.put("filterType", filterType);

        return ResponseEntity.ok(result);
    }

    /**
     * 卷积运算
     */
    @PostMapping("/convolution")
    public ResponseEntity<Map<String, Object>> convolution(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Number> xList = (List<Number>) params.get("signal1");
        @SuppressWarnings("unchecked")
        List<Number> hList = (List<Number>) params.get("signal2");

        double[] x = xList.stream().mapToDouble(Number::doubleValue).toArray();
        double[] h = hList.stream().mapToDouble(Number::doubleValue).toArray();

        double[] convResult = dspService.convolution(x, h);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("result", convResult);
        result.put("length", convResult.length);

        return ResponseEntity.ok(result);
    }

    /**
     * 健康检查
     */
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("DSP Engine OK");
    }

    private double getDouble(Map<String, Object> map, String key, double defaultValue) {
        Object val = map.get(key);
        if (val instanceof Number n) return n.doubleValue();
        return defaultValue;
    }
}
