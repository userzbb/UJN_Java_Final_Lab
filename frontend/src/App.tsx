import { BrowserRouter, Routes, Route, NavLink } from 'react-router-dom'
import HomePage from './pages/HomePage'
import KnowledgePage from './pages/KnowledgePage'
import SignalGenerator from './components/SignalGenerator'
import FFTAnalyzer from './components/FFTAnalyzer'
import FilterDemo from './components/FilterDemo'
import SamplingDemo from './components/SamplingDemo'
import ConvolutionDemo from './components/ConvolutionDemo'

export default function App() {
  return (
    <BrowserRouter>
      <div className="app">
        <nav className="sidebar">
          <h2 className="logo">DSP 教学平台</h2>
          <ul>
            <li>
              <NavLink to="/" end>首页</NavLink>
            </li>
            <li className="nav-section">交互式演示</li>
            <li><NavLink to="/signal">信号生成器</NavLink></li>
            <li><NavLink to="/fft">FFT 频谱分析</NavLink></li>
            <li><NavLink to="/filter">滤波器演示</NavLink></li>
            <li><NavLink to="/sampling">采样定理</NavLink></li>
            <li><NavLink to="/convolution">卷积演示</NavLink></li>
            <li className="nav-section">学习资源</li>
            <li><NavLink to="/knowledge">知识库</NavLink></li>
          </ul>
        </nav>
        <main className="content">
          <Routes>
            <Route path="/" element={<HomePage />} />
            <Route path="/signal" element={<SignalGenerator />} />
            <Route path="/fft" element={<FFTAnalyzer />} />
            <Route path="/filter" element={<FilterDemo />} />
            <Route path="/sampling" element={<SamplingDemo />} />
            <Route path="/convolution" element={<ConvolutionDemo />} />
            <Route path="/knowledge" element={<KnowledgePage />} />
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  )
}
