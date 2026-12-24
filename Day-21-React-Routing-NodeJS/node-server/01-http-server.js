// Exercise 4: a basic web server with ONLY the built-in "http" module (no Express, no npm packages).
import http from 'node:http'

const PORT = 3000

// The function is called for every request: req = what the browser sent, res = what we send back.
const server = http.createServer((req, res) => {
  console.log(`${req.method} ${req.url}`)

  if (req.url === '/') {
    res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' })
    res.end('<h1>Hello from Node.js</h1><p>This server uses only the built-in http module.</p>')
  } else if (req.url === '/about') {
    res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' })
    res.end('Student Management System - Node.js demo server')
  } else {
    res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' })
    res.end('404 - Page not found')
  }
})

server.listen(PORT, () => {
  console.log(`Server running at http://localhost:${PORT}`)
})
