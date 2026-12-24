// Exercise 5 (1/4): Node modules
import path from 'node:path' // built-in (core) module
import os from 'node:os' // built-in (core) module
import { average, total, PASS_MARK } from './mathUtils.js' // our own module (a relative path)

const marks = [88, 92, 79]
console.log('Total:', total(marks))
console.log('Average:', average(marks).toFixed(2))
console.log('Pass mark:', PASS_MARK)

console.log('--- built-in modules ---')
console.log('path.join:', path.join('data', 'students', 'list.json'))
console.log('file extension:', path.extname('report.final.pdf'))
console.log('operating system:', os.platform() === 'win32' ? 'Windows' : os.platform())
console.log('CPU cores > 0:', os.cpus().length > 0)

// Third-party modules come from npm: "npm install lodash" downloads it into node_modules, then
// import _ from 'lodash'   (or const _ = require('lodash') in a CommonJS file).
