import { useState, useRef, useLayoutEffect, useCallback } from 'react'
import * as echarts from 'echarts'
import { generateSignal } from '../api'

const waveTypes = [
  { value: 'sine', label: '正弦波' },
  { value: 'square', label: '方波' },
  { value: 'triangle', label: '三角波' },
  { value: 'sawtooth', label: '锯齿波' },
]

export default function SignalGenerator() {
  const chartRef = useRef<HTMLDivElement>(null)
  const chartInst = useRef<echarts.ECharts | null>(null)
  const [waveType, setWaveType] = useState('sine')
  const [frequency, setFrequency] = useState(5)
  const [amplitude, setAmplitude] = useState(1)
  const [phase, setPhase] = useState(0)
  const [sampleRate, setSampleRate] = useState(500)
  const [loading, setLoading] = useState(false)

  const updateChart = useCallback(async () => {
    setLoading(true)
    try {
      const data = await generateSignal({ waveType, frequency, amplitude, phase, sampleRate, duration: 1 })
      const chart = chartInst.current
      if (!chart) return
      chart.setOption({
        xAxis: { name: '时间 (s)', nameTextStyle: { color: '#8395a7' } },
        yAxis: { name: '幅度', nameTextStyle: { color: '#8395a7' } },
        series: [{
          data: data.signal.map((v: number, i: number) => [data.timeAxis[i], v]),
          type: 'line', showSymbol: false,
          smooth: data.signal.length > 300,
          lineStyle: { color: '#00d2ff', width: 1.5 },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(0,210,255,0.3)' },
            { offset: 1, color: 'rgba(0,210,255,0.02)' },
          ])},
        }],
      })
    } finally {
      setLoading(false)
    }
  }, [waveType, frequency, amplitude, phase, sampleRate])

  // useLayoutEffect ensures DOM is ready before chart init
  useLayoutEffect(() => {
    if (!chartRef.current) return
    const chart = echarts.init(chartRef.current)
    chartInst.current = chart
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { top: 20, right: 20, bottom: 40, left: 50 },
      xAxis: { type: 'value', axisLine: { lineStyle: { color: '#2a3a4a' } } },
      yAxis: { type: 'value', axisLine: { lineStyle: { color: '#2a3a4a' } } },
      series: [],
    })
    updateChart()

    const handleResize = () => chart.resize()
    window.addEventListener('resize', handleResize)

    return () => {
      window.removeEventListener('resize', handleResize)
      chart.dispose()
      chartInst.current = null
    }
  }, [])

  return (
    <div>
      <h2 style={{ color: '#fff', marginBottom: 20 }}>信号生成器</h2>
      <div className="card">
        <div className="controls">
          <div className="control-group">
            <label>波形类型</label>
            <select value={waveType} onChange={(e) => setWaveType(e.target.value)}>
              {waveTypes.map((w) => (
                <option key={w.value} value={w.value}>{w.label}</option>
              ))}
            </select>
          </div>
          <div className="control-group">
            <label>频率: <span className="control-value">{frequency} Hz</span></label>
            <input type="range" min={1} max={100} value={frequency}
              onChange={(e) => setFrequency(+e.target.value)} />
          </div>
          <div className="control-group">
            <label>幅度: <span className="control-value">{amplitude.toFixed(1)}</span></label>
            <input type="range" min={0.1} max={5} step={0.1} value={amplitude}
              onChange={(e) => setAmplitude(+e.target.value)} />
          </div>
          <div className="control-group">
            <label>相位: <span className="control-value">{phase} rad</span></label>
            <input type="range" min={0} max={6.28} step={0.1} value={phase}
              onChange={(e) => setPhase(+e.target.value)} />
          </div>
          <div className="control-group">
            <label>采样率: <span className="control-value">{sampleRate} Hz</span></label>
            <input type="range" min={50} max={2000} step={10} value={sampleRate}
              onChange={(e) => setSampleRate(+e.target.value)} />
          </div>
          <button className="btn btn-primary" onClick={updateChart} disabled={loading}>
            {loading ? '生成中...' : '刷新'}
          </button>
        </div>
        <div className="chart-container" ref={chartRef} />
      </div>
    </div>
  )
}
