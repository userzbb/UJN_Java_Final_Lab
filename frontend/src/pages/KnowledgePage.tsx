import { useState, useEffect } from 'react'
import katex from 'katex'
import 'katex/dist/katex.min.css'
import { getKnowledgeList } from '../api'

interface Knowledge {
  id: number
  title: string
  category: string
  content: string
  formula: string
  matlabCode: string
}

const categories = ['全部', '时域分析', '频域分析', '滤波器', '采样定理', '卷积']

export default function KnowledgePage() {
  const [items, setItems] = useState<Knowledge[]>([])
  const [expanded, setExpanded] = useState<number | null>(null)
  const [filter, setFilter] = useState('全部')

  useEffect(() => {
    const cat = filter === '全部' ? undefined : filter
    getKnowledgeList(cat).then(setItems).catch(console.error)
  }, [filter])

  return (
    <div>
      <h2 style={{ color: '#fff', marginBottom: 20 }}>DSP 知识库</h2>
      <div className="filter-bar">
        {categories.map((cat) => (
          <button
            key={cat}
            className={`filter-btn ${filter === cat ? 'active' : ''}`}
            onClick={() => setFilter(cat)}
          >
            {cat}
          </button>
        ))}
      </div>
      <div className="knowledge-list">
        {items.map((item) => (
          <div
            key={item.id}
            className={`knowledge-item ${expanded === item.id ? 'expanded' : ''}`}
            onClick={() => setExpanded(expanded === item.id ? null : item.id)}
          >
            <span className="category">{item.category}</span>
            <h3>{item.title}</h3>
            {expanded === item.id && (
              <div className="detail">
                <p>{item.content}</p>
                {item.formula && (
                  <p
                    className="formula"
                    dangerouslySetInnerHTML={{
                      __html: katex.renderToString(item.formula, { throwOnError: false, displayMode: false }),
                    }}
                  />
                )}
                {item.matlabCode && <pre>{item.matlabCode}</pre>}
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  )
}
