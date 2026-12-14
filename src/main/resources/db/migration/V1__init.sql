create table usuario (
  id bigint generated always as identity primary key,
  nome varchar(120) not null,
  email varchar(180) not null unique,
  senha_hash varchar(100) not null,
  perfil varchar(20) not null
);
create table restaurante (
  id bigint generated always as identity primary key,
  dono_id bigint not null references usuario(id),
  nome varchar(120) not null,
  descricao varchar(500),
  endereco varchar(250) not null,
  aberto boolean not null,
  imagem_chave varchar(200)
);
create table item_cardapio (
  id bigint generated always as identity primary key,
  restaurante_id bigint not null references restaurante(id),
  nome varchar(120) not null,
  descricao varchar(500),
  preco numeric(10,2) not null check (preco > 0),
  disponivel boolean not null,
  removido boolean not null default false,
  imagem_chave varchar(200)
);
create table pedido (
  id bigint generated always as identity primary key,
  cliente_id bigint not null references usuario(id),
  restaurante_id bigint not null references restaurante(id),
  status varchar(30) not null,
  total numeric(12,2) not null,
  endereco_entrega varchar(250) not null,
  criado_em timestamptz not null,
  versao bigint not null
);
create table item_pedido (
  id bigint generated always as identity primary key,
  pedido_id bigint not null references pedido(id),
  item_cardapio_id bigint not null references item_cardapio(id),
  nome varchar(120) not null,
  preco_unitario numeric(10,2) not null,
  quantidade int not null check (quantidade > 0)
);
create index on item_cardapio (restaurante_id);
create index on pedido (cliente_id);
create index on pedido (restaurante_id);
create index on item_pedido (pedido_id);
