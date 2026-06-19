import { Link } from 'react-router-dom'

const features = [
  { to: '/signal', title: '信号生成器', desc: '正弦/方波/三角波/锯齿波，实时调参绘制波形' },
  { to: '/fft', title: 'FFT 频谱分析', desc: '快速傅里叶变换，直观展示信号频率成分' },
  { to: '/filter', title: '滤波器演示', desc: 'FIR低通/高通/带通滤波器，对比滤波前后效果' },
  { to: '/sampling', title: '采样定理', desc: '奈奎斯特采样定理演示，直观理解混叠现象' },
  { to: '/convolution', title: '卷积演示', desc: '两信号卷积运算，理解系统输入输出关系' },
  { to: '/knowledge', title: 'DSP 知识库', desc: 'FFT、FIR、采样定理等核心知识点与MATLAB示例' },
]

export default function HomePage() {
  return (
    <div className="hero">
      <h1><span>DSP</span> 交互式教学平台</h1>
      <p>基于通信工程专业，通过可视化交互演示帮助理解数字信号处理核心概念</p>
      <div className="feature-grid">
        {features.map((f) => (
          <Link key={f.to} to={f.to} className="feature-item">
            <h3>{f.title}</h3>
            <p>{f.desc}</p>
          </Link>
        ))}
      </div>
    </div>
  )
}
