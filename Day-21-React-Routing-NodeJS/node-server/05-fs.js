// Exercise 5 (4/4): the file system (fs) module
import fs from 'node:fs'
import { appendFile, mkdir, readFile, readdir, rm, stat, writeFile } from 'node:fs/promises'

await mkdir('output', { recursive: true })

// Synchronous: blocks until done (fine for start-up code, bad inside a busy server)
const sync = fs.readFileSync('data/sample.txt', 'utf-8')
console.log('readFileSync, lines:', sync.trim().split('\n').length)

// Asynchronous with promises: the server can serve other requests while the disk works
const text = await readFile('data/sample.txt', 'utf-8')
console.log('readFile, first line:', text.split('\n')[0])

await writeFile('output/notes.txt', 'Line 1\n') // creates or overwrites
await appendFile('output/notes.txt', 'Line 2\n') // adds to the end
console.log('notes.txt:', JSON.stringify(await readFile('output/notes.txt', 'utf-8')))

const info = await stat('output/notes.txt')
console.log('stat: size =', info.size, 'bytes, isFile =', info.isFile(), ', isDirectory =', info.isDirectory())

console.log('files in data/:', await readdir('data'))

// JSON: read a file, change the data, write it back
const students = JSON.parse(await readFile('data/students.json', 'utf-8'))
const cse = students.filter((s) => s.department === 'CSE')
await writeFile('output/cse-students.json', JSON.stringify(cse, null, 2))
console.log('CSE students saved:', cse.map((s) => s.name).join(', '))

// Handling errors: reading a file that does not exist
try {
  await readFile('data/missing.txt', 'utf-8')
} catch (error) {
  console.log('error code:', error.code, '(file not found)')
}

await rm('output/notes.txt')
console.log('notes.txt deleted')
