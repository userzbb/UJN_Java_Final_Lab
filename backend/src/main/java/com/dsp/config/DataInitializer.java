package com.dsp.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbc;

    public DataInitializer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        initKnowledge();
        initExercises();
    }

    private void initKnowledge() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM knowledge", Integer.class);
        if (count != null && count > 0) return;

        jdbc.update("""
            INSERT INTO knowledge (title, category, content, formula, matlab_code) VALUES
            ('正弦信号', '时域分析',
             '正弦信号是最基本的周期信号，表达式为 x(t) = A·sin(2πft + φ)，其中A为幅度，f为频率，φ为相位。',
             'x(t) = A \\cdot \\sin(2\\pi f t + \\phi)',
             'fs = 1000; t = 0:1/fs:1; A = 1; f = 5; phi = 0; x = A*sin(2*pi*f*t + phi); plot(t,x);'),
            ('傅里叶变换 (FFT)', '频域分析',
             '傅里叶变换将时域信号转换到频域，揭示信号的频率成分。FFT是快速算法，复杂度O(N·logN)。',
             'X(f) = \\int x(t) \\cdot e^{-j2\\pi f t}\\,dt',
             'fs = 1000; t = 0:1/fs:1; x = sin(2*pi*50*t) + 0.5*sin(2*pi*120*t); X = fft(x); N = length(x); f = (0:N-1)*fs/N; plot(f(1:N/2),abs(X(1:N/2)));'),
            ('FIR 滤波器', '滤波器',
             'FIR（有限冲激响应）滤波器采用滑动窗口加权平均。阶数越高滤波越陡峭，无反馈结构保证了稳定性。',
             'y[n] = \\sum_{k=0}^{N-1} b_k \\cdot x[n-k]',
             'b = fir1(50, 0.3); % 50阶低通滤波器 freqz(b,1);'),
            ('IIR 滤波器', '滤波器',
             'IIR（无限冲激响应）滤波器利用反馈结构，以更低阶数实现陡峭滤波，但存在相位失真和稳定性问题。',
             'y[n] = \\sum b_k \\cdot x[n-k] - \\sum a_k \\cdot y[n-k]',
             '[b,a] = butter(5, 0.3, ''low''); % 5阶巴特沃斯低通 freqz(b,a);'),
            ('采样定理', '采样定理',
             '奈奎斯特采样定理：采样频率fs必须大于信号最高频率的2倍（fs > 2fmax），否则会产生混叠失真。',
             'f_s \\ge 2 \\cdot f_{\\text{max}}',
             'f = 5; fs1 = 9; fs2 = 30; t1 = 0:1/fs1:1; t2 = 0:1/fs2:1; x1 = sin(2*pi*f*t1); x2 = sin(2*pi*f*t2); subplot(2,1,1); plot(t1,x1); title(''欠采样混叠''); subplot(2,1,2); plot(t2,x2); title(''正常采样'');'),
            ('卷积运算', '卷积',
             '卷积是信号处理中的基本运算，描述系统输入输出关系：输出 = 输入 ⊗ 冲激响应。',
             'y[n] = \\sum_{k} x[k] \\cdot h[n-k]',
             'x = [1 2 3 4]; h = [0.5 0.5]; y = conv(x,h); stem(y);')
            """);
    }

    private void initExercises() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM exercise", Integer.class);
        if (count != null && count > 0) return;

        jdbc.update("""
            INSERT INTO exercise (question, answer, difficulty, knowledge_id) VALUES
            ('奈奎斯特采样定理要求采样频率至少是信号最高频率的多少倍？',
             '2倍。即 fs ≥ 2·f_max，其中fs为采样频率，f_max为信号最高频率分量。', 1, 5),
            ('FFT算法的时间复杂度是多少？',
             'O(N·logN)，其中N为采样点数。相比直接计算DFT的O(N²)，FFT大大提高了计算效率。', 2, 2),
            ('FIR滤波器和IIR滤波器的主要区别是什么？',
             'FIR滤波器没有反馈结构，总是稳定的，相位可以做到线性，但需要较高阶数。IIR滤波器有反馈结构，用更低的阶数就能实现陡峭的滤波效果，但可能存在稳定性和相位失真问题。', 2, 3)
            """);
    }
}
