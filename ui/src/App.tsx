import { useEffect, useMemo, useState } from 'react'
import './App.css'

type CellSymbol = 'CROSS' | 'NOUGHT'
type SessionStatus = 'CREATED' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED'
type GameStatus = 'IN_PROGRESS' | 'WIN' | 'DRAWN'

type MoveRecord = {
  id: string
  sessionId: string
  gameId: string
  moveNumber: number
  playerName: string
  cell: CellSymbol
  position: number
  resultStatus: GameStatus
  boardCellsBeforeMove: string
  boardCellsAfterMove: string
  createdAt: string
  lastUpdatedAt?: string
}

type SessionResponse = {
  id: string
  gameId: string
  playerCrossName: string
  playerNoughtName: string
  currentTurn: CellSymbol | null
  status: SessionStatus
  gameStatus: GameStatus
  winner: CellSymbol | null
  boardCells: string
  moveHistory?: MoveHistoryResponse
  createdAt: string
  lastUpdatedAt: string
}

type MoveHistoryResponse = {
  sessionId: string
  moves: MoveRecord[]
}

type SessionEventResponse = {
  session: SessionResponse
  moveHistory: MoveHistoryResponse
}

type WinningLine = {
  positions: number[]
  className: string
}

type ProblemDetail = {
  detail?: string
  title?: string
  status?: number
  engineStatusCode?: number
  retryable?: boolean
}

type ApiError = {
  message: string
  detail?: string
  status?: number
  retryable?: boolean
}

const API_BASE = import.meta.env.VITE_API_BASE ?? 'http://localhost:8080/api'
const EMPTY_BOARD = '---------'
const WINNING_LINES: WinningLine[] = [
  { positions: [0, 1, 2], className: 'line-row-1' },
  { positions: [3, 4, 5], className: 'line-row-2' },
  { positions: [6, 7, 8], className: 'line-row-3' },
  { positions: [0, 3, 6], className: 'line-col-1' },
  { positions: [1, 4, 7], className: 'line-col-2' },
  { positions: [2, 5, 8], className: 'line-col-3' },
  { positions: [0, 4, 8], className: 'line-diagonal-down' },
  { positions: [2, 4, 6], className: 'line-diagonal-up' },
]

const STATUS_LABEL: Record<string, string> = {
  CREATED: 'Created',
  IN_PROGRESS: 'In progress',
  COMPLETED: 'Completed',
  FAILED: 'Failed',
  WIN: 'Win',
  DRAWN: 'Draw',
  CROSS: 'X',
  NOUGHT: 'O',
}

function App() {
  const [sessions, setSessions] = useState<SessionResponse[]>([])
  const [session, setSession] = useState<SessionResponse | null>(null)
  const [moveHistory, setMoveHistory] = useState<MoveRecord[]>([])
  const [selectedMove, setSelectedMove] = useState<number | null>(null)
  const [error, setError] = useState<ApiError | null>(null)
  const [loading, setLoading] = useState(false)

  const isSimulationActive = session?.status === 'IN_PROGRESS'
  const selectedRecord = selectedMove == null
    ? null
    : moveHistory.find((move) => move.moveNumber === selectedMove) ?? null
  const board = selectedRecord == null
    ? session?.boardCells
    : selectedRecord.boardCellsAfterMove
  const boardCells = board ?? EMPTY_BOARD
  const winner = winningCell(session, selectedRecord)
  const winningLine = findWinningLine(boardCells, winner)
  const sessionTitle = session ? shortId(session.id) : 'No session'
  const boardTitle = selectedRecord ? `Move ${selectedRecord.moveNumber}` : 'Current board'
  const outcome = useMemo(() => outcomeText(session), [session])

  useEffect(() => {
    void loadSessions(true, true)
  }, [])

  useEffect(() => {
    if (!session) {
      return
    }

    const events = new EventSource(`${API_BASE}/sessions/${session.id}/events`)
    events.addEventListener('session', (event) => {
      const payload = JSON.parse(event.data) as SessionEventResponse
      setError(null)
      setSession(payload.session)
      setMoveHistory(payload.moveHistory.moves)
      setSessions((current) => upsertSession(current, payload.session))
    })
    events.onerror = () => {
      setError({
        message: 'Live updates disconnected',
        detail: 'The UI will reconnect automatically. Use Refresh if the board looks stale.',
        retryable: true,
      })
    }

    return () => events.close()
  }, [session?.id])

  async function request<T>(path: string, options?: RequestInit, showLoading = true): Promise<T> {
    setError(null)
    if (showLoading) {
      setLoading(true)
    }
    try {
      const response = await fetch(`${API_BASE}${path}`, options)
      if (!response.ok) {
        const problem = await readProblem(response)
        throw toApiError(response.status, problem)
      }
      return await response.json()
    } catch (e) {
      setError(normalizeError(e))
      throw e
    } finally {
      if (showLoading) {
        setLoading(false)
      }
    }
  }

  async function readProblem(response: Response): Promise<ProblemDetail> {
    try {
      const contentType = response.headers.get('content-type') ?? ''
      if (contentType.includes('application/json') || contentType.includes('application/problem+json')) {
        return await response.json()
      }
      const text = await response.text()
      return { detail: text || response.statusText, status: response.status }
    } catch {
      return { detail: `Request failed with status ${response.status}` }
    }
  }

  async function createSession() {
    const created = await request<SessionResponse>(
      '/sessions',
      { method: 'POST' },
    )
    setSession(created)
    setMoveHistory([])
    setSelectedMove(null)
    await loadSessions(false, false)
    return created
  }

  async function startSimulation() {
    const activeSession = session ?? await createSession()
    const updated = await request<SessionResponse>(`/sessions/${activeSession.id}/simulate`, { method: 'POST' })
    setSession(updated)
    await loadSessions(false, false)
    setSelectedMove(null)
  }

  async function refresh() {
    await loadSessions(true, false)
    if (session) {
      await refreshSession(session.id, false)
    }
  }

  async function loadSessions(showLoading: boolean, selectFirst: boolean) {
    const loaded = await request<SessionResponse[]>('/sessions', undefined, showLoading)
    setSessions(loaded)
    if (selectFirst && !session && loaded.length > 0) {
      await openSession(loaded[0].id, false)
    }
    return loaded
  }

  async function openSession(sessionId: string, showLoading = true) {
    setSelectedMove(null)
    await refreshSession(sessionId, showLoading)
  }

  async function refreshSession(sessionId: string, showLoading: boolean) {
    const updated = await request<SessionResponse>(`/sessions/${sessionId}`, undefined, showLoading)
    setSession(updated)
    setMoveHistory(updated.moveHistory?.moves ?? [])
  }

  return (
    <main className="app-shell">
      <header className="toolbar">
        <div className="toolbar-copy">
          <h1>Game Sessions</h1>
          <p title={session?.id}>{sessions.length} sessions · {sessionTitle}</p>
        </div>
        <div className="actions">
          <button onClick={createSession} disabled={loading}>New Session</button>
          <button onClick={startSimulation} disabled={loading || isSimulationActive || session?.status === 'COMPLETED'}>
            Start Simulation
          </button>
          <button onClick={refresh} disabled={loading}>Refresh</button>
        </div>
      </header>

      {error && (
        <div className="error-banner" role="alert">
          <span className="error-label">{error.status ? `HTTP ${error.status}` : 'Connection'}</span>
          <strong>{error.message}</strong>
          {error.detail && <span>{error.detail}</span>}
        </div>
      )}

      <section className="workspace">
        <div className="sessions-panel">
          <div className="panel-title">
            <h2>Sessions</h2>
            <span>{sessions.length}</span>
          </div>
          <div className="sessions-list">
            {sessions.length === 0 && (
              <div className="empty-state">No sessions yet</div>
            )}
            {sessions.map((item) => (
              <button
                className={session?.id === item.id ? 'session-item is-selected' : 'session-item'}
                key={item.id}
                onClick={() => openSession(item.id)}
                title={item.id}
              >
                <span className="session-item-main">
                  <span>
                    <strong>{shortId(item.id)}</strong>
                    <small>{sessionPlayers(item)}</small>
                  </span>
                  <small className="session-outcome">{sessionOutcome(item)}</small>
                </span>
                <span className="session-item-meta">
                  <small className={statusClass(item.status)}>{label(item.status)}</small>
                  <small className={gameStatusClass(item.gameStatus)}>{label(item.gameStatus)}</small>
                  <small title={formatFullDate(item.lastUpdatedAt)}>{formatDate(item.lastUpdatedAt)}</small>
                </span>
              </button>
            ))}
          </div>
        </div>

        <div className="board-panel">
          <div className="panel-title">
            <h2>{boardTitle}</h2>
            <span className={isSimulationActive ? 'live-indicator is-live' : 'live-indicator'}>
              {isSimulationActive ? 'Live' : 'Idle'}
            </span>
          </div>
          <div className="meta">
            <span className={session ? statusClass(session.status) : 'status-pill status-empty'}>
              Session: {session ? label(session.status) : 'None'}
            </span>
            <span className={session ? gameStatusClass(session.gameStatus) : 'status-pill status-empty'}>
              Game: {session ? label(session.gameStatus) : 'Unknown'}
            </span>
            <span className="status-pill status-outcome">{outcome}</span>
          </div>
          <div className="board">
            {boardCells.split('').map((cell, index) => (
              <div className={`cell ${cellClass(cell)} ${winningLine?.positions.includes(index) ? 'is-winning' : ''}`} key={index}>
                {cell === '-' ? '' : cell}
              </div>
            ))}
            {winningLine && <div className={`win-line ${winningLine.className}`} />}
          </div>
          {session && (
            <dl className="session-details">
              <div>
                <dt>Game</dt>
                <dd title={session.gameId}>{shortId(session.gameId)}</dd>
              </div>
              <div>
                <dt>X</dt>
                <dd title={session.playerCrossName}>{session.playerCrossName}</dd>
              </div>
              <div>
                <dt>O</dt>
                <dd title={session.playerNoughtName}>{session.playerNoughtName}</dd>
              </div>
            </dl>
          )}
        </div>

        <div className="history-panel">
          <div className="panel-title">
            <h2>Move History</h2>
            <span>{moveHistory.length}</span>
          </div>
          <div className="history-list">
            <button
              className={selectedMove == null ? 'history-item is-selected' : 'history-item'}
              onClick={() => setSelectedMove(null)}
              disabled={!session}
            >
              <span>Current board</span>
              <small>{session ? label(session.gameStatus) : '-'}</small>
            </button>
            {moveHistory.map((move) => (
              <button
                className={selectedMove === move.moveNumber ? 'history-item is-selected' : 'history-item'}
                key={move.id}
                onClick={() => setSelectedMove(move.moveNumber)}
                title={`${move.moveNumber}. ${move.playerName}: ${label(move.cell)} to ${positionLabel(move.position)}`}
              >
                <span>
                  {move.moveNumber}. {move.playerName}
                </span>
                <small>
                  {label(move.cell)} to {positionLabel(move.position)} · {label(move.resultStatus)}
                </small>
              </button>
            ))}
          </div>
        </div>
      </section>
    </main>
  )
}

function normalizeError(error: unknown): ApiError {
  if (isApiError(error)) {
    return error
  }
  if (error instanceof TypeError) {
    return {
      message: 'Session service is unreachable',
      detail: `Check that game-session-service is running and API base is ${API_BASE}.`,
      retryable: true,
    }
  }
  if (error instanceof Error) {
    return { message: error.message }
  }
  return { message: 'Unexpected UI error' }
}

function toApiError(status: number, problem: ProblemDetail): ApiError {
  const detail = problem.detail || problem.title
  if (status === 404) {
    return { message: 'Session was not found', detail, status }
  }
  if (status === 409) {
    return { message: 'Session cannot be changed right now', detail, status }
  }
  if (status === 502 || status === 503) {
    const engineStatus = problem.engineStatusCode ? ` Engine status: ${problem.engineStatusCode}.` : ''
    return {
      message: problem.retryable ? 'Game engine is temporarily unavailable' : 'Game engine rejected the request',
      detail: `${detail ?? 'The session service could not complete the game engine call.'}${engineStatus}`,
      status,
      retryable: problem.retryable,
    }
  }
  if (status >= 500) {
    return { message: 'Session service failed', detail: detail ?? 'Unexpected server error.', status }
  }
  return { message: detail ?? `Request failed with status ${status}`, status }
}

function isApiError(error: unknown): error is ApiError {
  return typeof error === 'object' && error !== null && 'message' in error
}

function outcomeText(session: SessionResponse | null): string {
  if (!session) {
    return 'Turn: -'
  }
  if (session.status === 'FAILED') {
    return 'Simulation failed'
  }
  if (session.winner) {
    return `Winner: ${label(session.winner)}`
  }
  if (session.gameStatus === 'DRAWN') {
    return 'Draw'
  }
  return `Turn: ${session.currentTurn ? label(session.currentTurn) : '-'}`
}

function sessionPlayers(session: SessionResponse): string {
  return `${session.playerCrossName} vs ${session.playerNoughtName}`
}

function sessionOutcome(session: SessionResponse): string {
  if (session.status === 'FAILED') {
    return 'Failed'
  }
  if (session.winner) {
    return `${label(session.winner)} won`
  }
  if (session.gameStatus === 'DRAWN') {
    return 'Draw'
  }
  return `${label(session.currentTurn ?? 'CROSS')} turn`
}

function statusClass(status: SessionStatus): string {
  return `status-pill status-${status.toLowerCase().replace('_', '-')}`
}

function gameStatusClass(status: GameStatus): string {
  return `status-pill game-${status.toLowerCase().replace('_', '-')}`
}

function label(value: string): string {
  return STATUS_LABEL[value] ?? value
}

function cellClass(cell: string): string {
  if (cell === 'X') return 'is-cross'
  if (cell === 'O') return 'is-nought'
  return ''
}

function winningCell(session: SessionResponse | null, selectedRecord: MoveRecord | null): CellSymbol | null {
  if (selectedRecord) {
    return selectedRecord.resultStatus === 'WIN' ? selectedRecord.cell : null
  }
  return session?.winner ?? null
}

function findWinningLine(boardCells: string, winner: CellSymbol | null): WinningLine | null {
  if (!winner) {
    return null
  }
  const winnerSymbol = label(winner)
  return WINNING_LINES.find((line) =>
    line.positions.every((position) => boardCells[position] === winnerSymbol),
  ) ?? null
}

function positionLabel(position: number): string {
  return `row ${Math.floor(position / 3) + 1}, col ${(position % 3) + 1}`
}

function shortId(id: string): string {
  return id.slice(0, 8)
}

function formatDate(value: string): string {
  return new Intl.DateTimeFormat(undefined, {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  }).format(new Date(value))
}

function formatFullDate(value: string): string {
  return new Intl.DateTimeFormat(undefined, {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  }).format(new Date(value))
}

function upsertSession(sessions: SessionResponse[], updated: SessionResponse): SessionResponse[] {
  const index = sessions.findIndex((item) => item.id === updated.id)
  if (index < 0) {
    return [updated, ...sessions]
  }
  return sessions.map((item) => item.id === updated.id ? updated : item)
}

export default App
