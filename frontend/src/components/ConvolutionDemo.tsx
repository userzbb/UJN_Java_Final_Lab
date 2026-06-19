import { useState, useRef, useLayoutEffect } from 'react'
import * as echarts from 'echarts'
import { convolution } from '../api'

const presets = {
  rect: [1, 1, 1, 1, 1],
  ramp: [0, 0.25, 0.5, 0.75, 1],
  impulse: [1],
  exp: [1, 0.5, 0.25, 0.125, 0.0625],
  smooth: [0.2, 0.4, 0.6, 0.4, 0.2],
}

export default function ConvolutionDemo() {
  const s1Ref = useRef<HTMLDivElement>(null)
  const s2Ref = useRef<HTMLDivElement>(null)
  const resultRef = useRef<HTMLDivElement>(null)
  const s1Inst = useRef<echarts.ECharts | null>(null)
  const s2Inst = useRef<echarts.ECharts | null>(null)
  const resultInst = useRef<echarts.ECharts | null>(null)
  const [sig1, setSig1] = useState([1, 1, 1, 1, 1])
  const [sig2, setSig2] = useState([1, 0.5, 0.25])
  const [sig1Text, setSig1Text] = useState('1,1,1,1,1')
  const [sig2Text, setSig2Text] = useState('1,0.5,0.25')
  const [result, setResult] = useState<number[]>([])
  const [loading, setLoading] = useState(false)

  const barChart = (inst: echarts.ECharts | null, data: number[], color: string) => {
    inst?.setOption({
      series: [{
        data: data.map((v, i) => [i, v]),
        type: 'bar', itemStyle: { color, borderRadius: [2, 2, 0, 0] },
      }],
      yAxis: { max: Math.max(...data) * 1.3 || 1 },
    })
  }

  const compute = async () => {
    setLoading(true)
    try {
      const res = await convolution(sig1, sig2)
      setResult(res.result)
      barChart(s1Inst.current, sig1, '#00d2ff')
      barChart(s2Inst.current, sig2, '#7b2ff7')
      barChart(resultInst.current, res.result, '#00e676')
    } finally {
      setLoading(false)
    }
  }

  useLayoutEffect(() => {
    const initBar = (el: HTMLElement | null) => {
      const chart = echarts.init(el!)
      chart.setOption({
        tooltip: { trigger: 'axis' },
        grid: { top: 15, right: 15, bottom: 25, left: 35 },
        xAxis: { type: 'value', axisLine: { lineStyle: { color: '#2a3a4a' } } },
        yAxis: { type: 'value', axisLine: { lineStyle: { color: '#2a3a4a' } } },
        series: [],
      })
      return chart
    }

    const c1 = initBar(s1Ref.current); s1Inst.current = c1
    const c2 = initBar(s2Ref.current); s2Inst.current = c2
    const c3 = initBar(resultRef.current); resultInst.current = c3

    compute()

    const onResize = () => { c1.resize(); c2.resize(); c3.resize() }
    window.addEventListener('resize', onResize)
    return () => {
      window.removeEventListener('resize', onResize)
      c1.dispose(); c2.dispose(); c3.dispose()
      s1Inst.current = null; s2Inst.current = null; resultInst.current = null
    }
  }, [])

  const applyPreset = (key: string) => {
    const arr = presets[key as keyof typeof presets]
    setSig1(arr)
    setSig1Text(arr.join(','))
  }

  const apply = () => {
    const arr1 = sig1Text.split(',').map(Number).filter((n) => !isNaN(n))
    const arr2 = sig2Text.split(',').map(Number).filter((n) => !isNaN(n))
    if (arr1.length === 0 || arr2.length === 0) return
    setSig1(arr1)
    setSig2(arr2)
    setTimeout(() => compute(), 0)
  }

  return (
    <div>
      <h2 style={{ color: '#fff', marginBottom: 20 }}>卷积演示</h2>
      <div className="card">
        <div style={{ marginBottom: 16 }}>
          <span style={{ color: '#8395a7', fontSize: 12, marginRight: 8 }}>信号1 预设:</span>
          {Object.keys(presets).map((k) => (
            <button key={k} className="btn btn-outline" style={{ marginRight: 6, padding: '4px 10px', fontSize: 11 }}
              onClick={() => applyPreset(k)}>{k}</button>
          ))}
        </div>
        <div className="controls" style={{ alignItems: 'center' }}>
          <div className="control-group">
            <label>信号1 x[n] (逗号分隔)</label>
            <input
              value={sig1Text}
              onChange={(e) => setSig1Text(e.target.value)}
              style={{
                background: 'var(--bg)', color: '#00d2ff', border: '1px solid var(--border)',
                borderRadius: 4, padding: '6px 10px', fontFamily: 'monospace', width: 220,
              }}
            />
          </div>
          <span style={{ fontSize: 24, color: '#8395a7', marginTop: 16 }}>⊗</span>
          <div className="control-group">
            <label>信号2 h[n] (逗号分隔)</label>
            <input
              value={sig2Text}
              onChange={(e) => setSig2Text(e.target.value)}
              style={{
                background: 'var(--bg)', color: '#7b2ff7', border: '1px solid var(--border)',
                borderRadius: 4, padding: '6px 10px', fontFamily: 'monospace', width: 220,
              }}
            />
          </div>
          <button className="btn btn-primary" onClick={apply} disabled={loading}>
            {loading ? '计算中...' : '卷积 ⊗'}
          </button>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: 16, marginTop: 20 }}>
          <div>
            <div className="card-title" style={{ color: '#00d2ff' }}>x[n]</div>
            <div className="chart-container" style={{ height: 200 }} ref={s1Ref} />
          </div>
          <div>
            <div className="card-title" style={{ color: '#7b2ff7' }}>h[n]</div>
            <div className="chart-container" style={{ height: 200 }} ref={s2Ref} />
          </div>
          <div>
            <div className="card-title" style={{ color: '#00e676' }}>x[n] ⊗ h[n]</div>
            <div className="chart-container" style={{ height: 200 }} ref={resultRef} />
          </div>
        </div>
        {result.length > 0 && (
          <div style={{ marginTop: 16, padding: '12px 16px', background: 'var(--bg)', borderRadius: 4, fontSize: 13 }}>
            <span style={{ color: '#8395a7' }}>结果: </span>
            <span style={{ color: '#00e676', fontFamily: 'monospace' }}>
              [{result.map((v) => v.toFixed(2)).join(', ')}]
            </span>
            <span style={{ color: '#8395a7', marginLeft: 12 }}>长度: {result.length}</span>
          </div>
        )}
      </div>
    </div>
  )
}
