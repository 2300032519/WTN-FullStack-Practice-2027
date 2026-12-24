// The older module system, CommonJS: require() and module.exports. Files ending in .cjs always use it.
const path = require('node:path')

function greet(name) {
  return `Hello, ${name}`
}
module.exports = { greet }

if (require.main === module) {
  console.log(greet('CommonJS'), '-', path.basename(__filename))
}
