// Load a CommonJS module with selected dependency replacements.
// Used by node:test to isolate service tests from Prisma and external services.

const Module = require("node:module");

function loadModuleWithMocks(modulePath, replacementsByParent) {
  const target = require.resolve(modulePath);
  const originalLoad = Module._load;

  Module._load = function mockedLoad(request, parent, isMain) {
    const replacements = replacementsByParent[parent?.filename];
    if (replacements && Object.prototype.hasOwnProperty.call(replacements, request)) {
      return replacements[request];
    }
    return originalLoad.call(this, request, parent, isMain);
  };

  delete require.cache[target];
  try {
    return require(target);
  } finally {
    Module._load = originalLoad;
  }
}

module.exports = { loadModuleWithMocks };
