// Exercise 5 (3/4): Streams process data piece by piece (chunks), so a big file never has to fit in memory.
import { createReadStream, createWriteStream } from 'node:fs'
import { mkdir, readFile } from 'node:fs/promises'
import { Transform } from 'node:stream'
import { pipeline } from 'node:stream/promises'

await mkdir('output', { recursive: true })

// 1. A readable stream: small chunks (16 bytes) so that we can see the pieces
let chunks = 0
const reader = createReadStream('data/sample.txt', { highWaterMark: 16 })
reader.on('data', (chunk) => {
  chunks++
  if (chunks <= 3) console.log(`chunk ${chunks}:`, JSON.stringify(chunk.toString()))
})
await new Promise((resolve) => reader.on('end', resolve))
console.log('total chunks:', chunks)

// 2. pipeline: read -> transform -> write. A Transform changes the data that flows through it.
const upperCase = new Transform({
  transform(chunk, encoding, callback) {
    callback(null, chunk.toString().toUpperCase())
  },
})

await pipeline(createReadStream('data/sample.txt'), upperCase, createWriteStream('output/sample-upper.txt'))
console.log('written output/sample-upper.txt:')
console.log(await readFile('output/sample-upper.txt', 'utf-8'))
