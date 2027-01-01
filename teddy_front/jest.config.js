/** @type {import('jest').Config} */
const config = {
  clearMocks: true,
  collectCoverage: true,
  // Le moteur par defaut (babel) ne charge pas les pages .vue qui importent une image
  coverageProvider: 'v8',
  coverageDirectory: "coverage",
  testEnvironment: "jest-environment-jsdom",
  transform: {
    '^.+\\.vue$': 'vue3-jest',
    '^.+\\.[tj]sx?$': 'babel-jest',
  },
  moduleFileExtensions: ['js', 'json', 'vue'],
  transformIgnorePatterns: [
    '/node_modules/(?!(axios)/)',
    '\\.pnp\\.[^\\/]+$'
  ],
  moduleNameMapper: {
    '\\.(jpg|jpeg|png|gif|svg)$': '<rootDir>/__mocks__/fileMock.js',
  },
};

module.exports = config;
