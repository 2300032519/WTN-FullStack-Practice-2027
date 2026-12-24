// Exercise 6: a Node.js server that returns student information as JSON (http module only).
//   GET /students                      -> all students
//   GET /students?department=CSE       -> students of one department
//   GET /students/3                    -> one student, or 404 with a JSON error
import http from 'node:http'
import { readFile } from 'node:fs/promises'

const PORT = 3001
const students = JSON.parse(await readFile(new URL('./data/students.json', import.meta.url), 'utf-8'))

// CORS headers let a browser app on another port (React on 5173) read the answer.
const HEADERS = {
  'Content-Type': 'application/json; charset=utf-8',
  'Access-Control-Allow-Origin': '*',
  'Access-Control-Allow-Methods': 'GET, OPTIONS',
  'Access-Control-Allow-Headers': 'Content-Type',
}

function sendJson(res, status, body) {
  res.writeHead(status, HEADERS)
  res.end(JSON.stringify(body, null, 2))
}

const server = http.createServer((req, res) => {
  const url = new URL(req.url, `http://${req.headers.host}`)
  console.log(`${req.method} ${url.pathname}${url.search}`)

  if (req.method === 'OPTIONS') {
    // the "preflight" request a browser sends before some cross-origin requests
    res.writeHead(204, HEADERS)
    return res.end()
  }
  if (req.method !== 'GET') {
    return sendJson(res, 405, { error: 'Only GET is supported' })
  }

  if (url.pathname === '/students') {
    const department = url.searchParams.get('department')
    const list = department ? students.filter((s) => s.department.toLowerCase() === department.toLowerCase()) : students
    return sendJson(res, 200, list)
  }

  const match = url.pathname.match(/^\/students\/(\d+)$/)
  if (match) {
    const student = students.find((s) => s.id === Number(match[1]))
    return student ? sendJson(res, 200, student) : sendJson(res, 404, { error: `Student not found with id: ${match[1]}` })
  }

  sendJson(res, 404, { error: 'Route not found' })
})

server.listen(PORT, () => console.log(`Students API running at http://localhost:${PORT}/students`))
