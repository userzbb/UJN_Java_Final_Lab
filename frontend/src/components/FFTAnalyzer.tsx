import { useState, useRef, useLayoutEffect, useCallback } from 'react'
import * as echarts from 'echarts'
import { generateSignal, computeFft } from '../api'

export default function FFTAnalyzer() {
  const timeChartRef = useRef<HTMLDivElement>(null)
  const freqChartRef = useRef<HTMLDivElement>(null)
  const timeInst = useRef<echarts.ECharts | null>(null)
  const freqInst = useRef<echarts.ECharts | null>(null)
  const [freq1, setFreq1] = useState(30)
  const [freq2, setFreq2] = useState(80)
  const [amp2, setAmp2] = useState(0.5)
  const [loading, setLoading] = useState(false)

  const update = useCallback(async () => {
    setLoading(true)
    try {
      const sr = 500
      const data = await generateSignal({ waveType: 'sine', frequency: freq1, amplitude: 1, phase: 0, sampleRate: sr, duration: 0.5 })
      const data2 = await generateSignal({ waveType: 'sine', frequency: freq2, amplitude: amp2, phase: 0, sampleRate: sr, duration: 0.5 })
      const combined = data.signal.map((v: number, i: number) => v + data2.signal[i])
      const fft = await computeFft(combined, sr)

      timeInst.current?.setOption({
        series: [{
          data: combined.map((v: number, i: number) => [i / sr, v]),
          type: 'line', showSymbol: false, smooth: true,
          lineStyle: { color: '#00d2ff', width: 1 },
        }],
      })

      freqInst.current?.setOption({
        series: [{
          data: fft.magnitude.slice(0, 100).map((v: number, i: number) => [fft.frequencyAxis[i], v]),
          type: 'bar',
          itemStyle: { color: '#7b2ff7' },
        }],
      })
    } finally {
      setLoading(false)
    }
  }, [freq1, freq2, amp2])

  useLayoutEffect(() => {
    const baseOpts = () => ({
      tooltip: { trigger: 'axis' as const },
      grid: { top: 20, right: 20, bottom: 40, left: 50 },
      xAxis: { type: 'value' as const, axisLine: { lineStyle: { color: '#2a3a4a' } } },
      yAxis: { type: 'value' as const, axisLine: { lineStyle: { color: '#2a3a4a' } } },
      series: [],
    })

    const tChart = echarts.init(timeChartRef.current!)
    timeInst.current = tChart
    tChart.setOption(baseOpts())

    const fChart = echarts.init(freqChartRef.current!)
    freqInst.current = fChart
    fChart.setOption(baseOpts())

    update()

    const onResize = () => { tChart.resize(); fChart.resize() }
    window.addEventListener('resize', onResize)

    return () => {
      window.removeEventListener('resize', onResize)
      tChart.dispose()
      fChart.dispose()
      timeInst.current = null
      freqInst.current = null
    }
  }, [])

  return (
    <div>
      <h2 style={{ color: '#fff', marginBottom: 20 }}>FFT 频谱分析</h2>
      <div className="card">
        <div className="controls">
          <div className="control-group">
            <label>信号1频率: <span className="control-value">{freq1} Hz</span></label>
            <input type="range" min={5} max={200} value={freq1}
              onChange={(e) => setFreq1(+e.target.value)} />
          </div>
          <div className="control-group">
            <label>信号2频率: <span className="control-value">{freq2} Hz</span></label>
            <input type="range" min={5} max={200} value={freq2}
              onChange={(e) => setFreq2(+e.target.value)} />
          </div>
          <div className="control-group">
            <label>信号2幅度: <span className="control-value">{amp2.toFixed(1)}</span></label>
            <input type="range" min={0} max={2} step={0.1} value={amp2}
              onChange={(e) => setAmp2(+e.target.value)} />
          </div>
          <button className="btn btn-primary" onClick={update} disabled={loading}>
            {loading ? '计算中...' : '刷新'}
          </button>
        </div>
        <div className="comparison-row">
          <div>
            <div className="card-title">时域波形 (叠加信号)</div>
            <div className="chart-container" ref={timeChartRef} />
          </div>
          <div>
            <div className="card-title">频谱图 (FFT)</div>
            <div className="chart-container" ref={freqChartRef} />
          </div>
        </div>
      </div>
    </div>
  )
}
