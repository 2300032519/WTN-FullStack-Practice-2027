// Exercise 5 (2/4): Buffers = fixed-size chunks of raw binary data (bytes). Files and network data arrive as buffers.
const text = Buffer.from('Student', 'utf-8')

console.log(text) // the bytes, shown in hexadecimal
console.log('length in bytes:', text.length)
console.log('as text:', text.toString())
console.log('as hex:', text.toString('hex'))
console.log('as base64:', text.toString('base64'))
console.log('first byte:', text[0], '=', String.fromCharCode(text[0]))

const empty = Buffer.alloc(5) // 5 bytes filled with 0
empty.write('Hi')
console.log('alloc + write:', empty, JSON.stringify(empty.toString().replace(/\0/g, '.')))

const joined = Buffer.concat([Buffer.from('Hello '), Buffer.from('Node')])
console.log('concat:', joined.toString())

// A character is not always one byte
console.log('"A" =', Buffer.byteLength('A'), 'byte, "\u20B9" (rupee sign) =', Buffer.byteLength('\u20B9'), 'bytes')
