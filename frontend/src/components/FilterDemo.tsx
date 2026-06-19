import { useState, useRef, useLayoutEffect, useCallback } from 'react'
import * as echarts from 'echarts'
import { generateSignal, filterSignal } from '../api'

const filterTypes = [
  { value: 'lowpass', label: '低通' },
  { value: 'highpass', label: '高通' },
  { value: 'bandpass', label: '带通' },
]

export default function FilterDemo() {
  const beforeRef = useRef<HTMLDivElement>(null)
  const afterRef = useRef<HTMLDivElement>(null)
  const coeffRef = useRef<HTMLDivElement>(null)
  const beforeInst = useRef<echarts.ECharts | null>(null)
  const afterInst = useRef<echarts.ECharts | null>(null)
  const coeffInst = useRef<echarts.ECharts | null>(null)
  const [filterType, setFilterType] = useState('lowpass')
  const [cutoff, setCutoff] = useState(50)
  const [cutoffHigh, setCutoffHigh] = useState(120)
  const [taps, setTaps] = useState(51)
  const [loading, setLoading] = useState(false)

  const SR = 500

  const update = useCallback(async () => {
    setLoading(true)
    try {
      const data = await generateSignal({ waveType: 'sine', frequency: 10, amplitude: 0.5, phase: 0, sampleRate: SR, duration: 0.5 })
      const noise = await generateSignal({ waveType: 'sine', frequency: 120, amplitude: 0.3, phase: 0, sampleRate: SR, duration: 0.5 })
      const combined = data.signal.map((v: number, i: number) => v + noise.signal[i])

      const result = await filterSignal(combined, filterType, cutoff, cutoffHigh, SR, taps)
      const t = combined.map((_: number, i: number) => i / SR)

      const updateChart = (inst: echarts.ECharts | null, signal: number[], color: string) => {
        inst?.setOption({
          series: [{
            data: signal.map((v: number, i: number) => [t[i], v]),
            type: 'line', showSymbol: false, smooth: true,
            lineStyle: { color, width: 1.5 },
          }],
        })
      }

      updateChart(beforeInst.current, combined, '#ff5252')
      updateChart(afterInst.current, result.filteredSignal, '#00e676')
      coeffInst.current?.setOption({
        series: [{
          data: result.firCoefficients.map((v: number, i: number) => [i, v]),
          type: 'bar',
          itemStyle: { color: '#ffd740' },
        }],
      })
    } finally {
      setLoading(false)
    }
  }, [filterType, cutoff, cutoffHigh, taps])

  useLayoutEffect(() => {
    const baseSignalOpts = () => ({
      tooltip: { trigger: 'axis' as const },
      grid: { top: 20, right: 20, bottom: 30, left: 45 },
      xAxis: { type: 'value' as const, axisLine: { lineStyle: { color: '#2a3a4a' } } },
      yAxis: { type: 'value' as const, axisLine: { lineStyle: { color: '#2a3a4a' } } },
      series: [],
    })

    const bChart = echarts.init(beforeRef.current!)
    beforeInst.current = bChart
    bChart.setOption(baseSignalOpts())

    const aChart = echarts.init(afterRef.current!)
    afterInst.current = aChart
    aChart.setOption(baseSignalOpts())

    const cChart = echarts.init(coeffRef.current!)
    coeffInst.current = cChart
    cChart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { top: 20, right: 20, bottom: 30, left: 45 },
      xAxis: { type: 'value', axisLine: { lineStyle: { color: '#2a3a4a' } } },
      yAxis: { type: 'value', axisLine: { lineStyle: { color: '#2a3a4a' } } },
      series: [],
    })

    update()

    const onResize = () => { bChart.resize(); aChart.resize(); cChart.resize() }
    window.addEventListener('resize', onResize)
    return () => {
      window.removeEventListener('resize', onResize)
      bChart.dispose(); aChart.dispose(); cChart.dispose()
      beforeInst.current = null; afterInst.current = null; coeffInst.current = null
    }
  }, [])

  return (
    <div>
      <h2 style={{ color: '#fff', marginBottom: 20 }}>FIR 滤波器演示</h2>
      <div className="card">
        <div className="controls">
          <div className="control-group">
            <label>滤波器类型</label>
            <select value={filterType} onChange={(e) => setFilterType(e.target.value)}>
              {filterTypes.map((f) => (
                <option key={f.value} value={f.value}>{f.label}</option>
              ))}
            </select>
          </div>
          <div className="control-group">
            <label>截止频率: <span className="control-value">{cutoff} Hz</span></label>
            <input type="range" min={5} max={200} value={cutoff}
              onChange={(e) => setCutoff(+e.target.value)} />
          </div>
          {filterType === 'bandpass' && (
            <div className="control-group">
              <label>高截止: <span className="control-value">{cutoffHigh} Hz</span></label>
              <input type="range" min={cutoff + 10} max={220} value={cutoffHigh}
                onChange={(e) => setCutoffHigh(+e.target.value)} />
            </div>
          )}
          <div className="control-group">
            <label>阶数: <span className="control-value">{taps}</span></label>
            <input type="range" min={11} max={101} step={10} value={taps}
              onChange={(e) => setTaps(+e.target.value)} />
          </div>
          <button className="btn btn-primary" onClick={update} disabled={loading}>
            {loading ? '计算中...' : '刷新'}
          </button>
        </div>
        <div className="comparison-row" style={{ marginBottom: 16 }}>
          <div>
            <div className="card-title" style={{ color: '#ff5252' }}>滤波前 (信号+噪声)</div>
            <div className="chart-container" ref={beforeRef} />
          </div>
          <div>
            <div className="card-title" style={{ color: '#00e676' }}>滤波后 (干净信号)</div>
            <div className="chart-container" ref={afterRef} />
          </div>
        </div>
        <div className="card-title" style={{ color: '#ffd740' }}>FIR 滤波器系数</div>
        <div className="chart-container" style={{ height: 200 }} ref={coeffRef} />
      </div>
    </div>
  )
}
