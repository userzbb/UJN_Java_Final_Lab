import { useState, useRef, useLayoutEffect, useCallback } from 'react'
import * as echarts from 'echarts'
import { generateSignal } from '../api'

export default function SamplingDemo() {
  const originalRef = useRef<HTMLDivElement>(null)
  const sampledRef = useRef<HTMLDivElement>(null)
  const origInst = useRef<echarts.ECharts | null>(null)
  const sampInst = useRef<echarts.ECharts | null>(null)
  const [signalFreq, setSignalFreq] = useState(50)
  const [sampleRate, setSampleRate] = useState(80)
  const [loading, setLoading] = useState(false)

  const nyquistOK = sampleRate > 2 * signalFreq

  const update = useCallback(async () => {
    setLoading(true)
    try {
      const hiRes = await generateSignal({ waveType: 'sine', frequency: signalFreq, amplitude: 1, phase: 0, sampleRate: 2000, duration: 0.2 })
      const loRes = await generateSignal({ waveType: 'sine', frequency: signalFreq, amplitude: 1, phase: 0, sampleRate: sampleRate, duration: 0.2 })
      const original = hiRes.signal
      const tOrig = hiRes.timeAxis

      origInst.current?.setOption({
        xAxis: { name: '时间 (s)', nameTextStyle: { color: '#8395a7' } },
        series: [{
          data: original.map((v: number, i: number) => [tOrig[i], v]),
          type: 'line', showSymbol: false, smooth: true,
          lineStyle: { color: '#00d2ff', width: 1.5 },
        }],
      })

      sampInst.current?.setOption({
        xAxis: { name: '时间 (s)', nameTextStyle: { color: '#8395a7' } },
        series: [
          {
            data: loRes.signal.map((v: number, i: number) => [loRes.timeAxis[i], v]),
            type: 'line', showSymbol: true, symbol: 'circle', symbolSize: 4,
            lineStyle: { color: '#ff5252', width: 1 },
            itemStyle: { color: '#ff5252' },
          },
          {
            data: original.map((v: number, i: number) => [tOrig[i], v]),
            type: 'line', showSymbol: false, smooth: true,
            lineStyle: { color: '#666', width: 0.5, type: 'dashed' },
          },
        ],
      })
    } finally {
      setLoading(false)
    }
  }, [signalFreq, sampleRate])

  useLayoutEffect(() => {
    const baseOpts = () => ({
      tooltip: { trigger: 'axis' as const },
      grid: { top: 20, right: 20, bottom: 40, left: 50 },
      xAxis: { type: 'value' as const, axisLine: { lineStyle: { color: '#2a3a4a' } } },
      yAxis: { type: 'value' as const, axisLine: { lineStyle: { color: '#2a3a4a' } } },
      series: [],
    })

    const oChart = echarts.init(originalRef.current!)
    origInst.current = oChart
    oChart.setOption(baseOpts())

    const sChart = echarts.init(sampledRef.current!)
    sampInst.current = sChart
    sChart.setOption(baseOpts())

    update()

    const onResize = () => { oChart.resize(); sChart.resize() }
    window.addEventListener('resize', onResize)
    return () => {
      window.removeEventListener('resize', onResize)
      oChart.dispose(); sChart.dispose()
      origInst.current = null; sampInst.current = null
    }
  }, [])

  return (
    <div>
      <h2 style={{ color: '#fff', marginBottom: 20 }}>采样定理演示</h2>
      <div className="card">
        <div className="controls">
          <div className="control-group">
            <label>信号频率: <span className="control-value">{signalFreq} Hz</span></label>
            <input type="range" min={5} max={200} value={signalFreq}
              onChange={(e) => setSignalFreq(+e.target.value)} />
          </div>
          <div className="control-group">
            <label>采样率: <span className="control-value">{sampleRate} Hz</span></label>
            <input type="range" min={10} max={500} step={5} value={sampleRate}
              onChange={(e) => setSampleRate(+e.target.value)} />
          </div>
          <div style={{
            padding: '8px 16px', borderRadius: 4, fontSize: 14, fontWeight: 600,
            background: nyquistOK ? 'rgba(0,230,118,0.15)' : 'rgba(255,82,82,0.15)',
            color: nyquistOK ? '#00e676' : '#ff5252',
          }}>
            fs = {Math.round(sampleRate / signalFreq * 10) / 10}x fmax &nbsp;
            ({nyquistOK ? '满足 Nyquist ✓' : '混叠中 ✗'})
          </div>
          <button className="btn btn-primary" onClick={update} disabled={loading}>
            {loading ? '计算中...' : '刷新'}
          </button>
        </div>
        <div className="comparison-row">
          <div>
            <div className="card-title">原始连续信号</div>
            <div className="chart-container" ref={originalRef} />
          </div>
          <div>
            <div className="card-title">采样点 (虚线=原始信号)</div>
            <div className="chart-container" ref={sampledRef} />
          </div>
        </div>
      </div>
    </div>
  )
}
