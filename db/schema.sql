-- Tabela de usuários (login/registro)
CREATE TABLE IF NOT EXISTS usuarios (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  nome TEXT NOT NULL,
  cpf TEXT NOT NULL UNIQUE,
  email TEXT NOT NULL UNIQUE,
  senha TEXT NOT NULL
);

-- Tabela de clientes (dados do cliente da lanhouse)
CREATE TABLE IF NOT EXISTS cliente (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  nome TEXT NOT NULL,
  cpf TEXT NOT NULL UNIQUE,
  telefone TEXT,
  email TEXT
);

-- Tabela de computadores
CREATE TABLE IF NOT EXISTS computador (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  numero INTEGER NOT NULL,
  status TEXT NOT NULL -- ex: 'Livre' ou 'Ocupado'
);

-- Tabela de sessões (uso do computador por um cliente)
CREATE TABLE IF NOT EXISTS sessao (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  id_cliente INTEGER NOT NULL,
  id_computador INTEGER NOT NULL,
  inicio TEXT NOT NULL, -- ISO-8601 datetime como String
  fim TEXT,             -- NULL enquanto a sessão estiver ativa
  FOREIGN KEY (id_cliente) REFERENCES cliente(id),
  FOREIGN KEY (id_computador) REFERENCES computador(id)
);

-- Índices úteis
CREATE INDEX IF NOT EXISTS idx_sessao_cliente ON sessao(id_cliente);
CREATE INDEX IF NOT EXISTS idx_sessao_computador ON sessao(id_computador);
