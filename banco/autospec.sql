-- AUTOSPEC: recomendacao de rodas e pneus compativeis com veiculos
-- Versao 1.0 (final) | 17/11/2026 | Autor: Mateus de Souza Amaral | MySQL 8.0+
--
-- RN01: so entra no atendimento o produto com compatibilidade com o veiculo.
-- RN02: preco e estoque nao podem ser negativos.
-- RN03: cada par veiculo/produto tem uma unica compatibilidade.
-- RN04: a quantidade de cada item vai de 1 a 8.
-- RN05: todo atendimento tem vendedor, cliente e veiculo cadastrados.
-- RN06: o vendedor nao pode ser supervisor de si mesmo.

-- 1. Banco (recriado a cada execucao, para rodar em servidor limpo)
drop database if exists autospec;
create database autospec character set utf8mb4 collate utf8mb4_unicode_ci;
use autospec;
-- Desliga o modo seguro do Workbench (so nesta sessao) para permitir UPDATE e DELETE sem chave primaria
set sql_safe_updates = 0;

-- 2. Tabelas
create table veiculo (
  id_veiculo int auto_increment primary key,
  marca varchar(50) not null,
  modelo varchar(60) not null,
  versao varchar(60) not null,
  ano smallint not null check (ano between 1950 and 2100),
  furacao varchar(10) not null,
  unique (marca, modelo, versao, ano)
);

-- Rodas e pneus na mesma tabela, separados pela coluna tipo
create table produto (
  id_produto int auto_increment primary key,
  tipo enum('roda','pneu') not null,
  marca varchar(50) not null,
  modelo varchar(60) not null,
  aro tinyint not null,
  medida varchar(40) not null,
  preco decimal(10,2) not null check (preco >= 0),
  estoque int not null default 0 check (estoque >= 0)
);

-- Tabela central: so e recomendado o que tem registro aqui
create table compatibilidade (
  id_compatibilidade int auto_increment primary key,
  id_veiculo int not null,
  id_produto int not null,
  unique (id_veiculo, id_produto),
  foreign key (id_veiculo) references veiculo (id_veiculo),
  foreign key (id_produto) references produto (id_produto)
);

-- id_supervisor e o autorrelacionamento (aponta para a propria tabela)
create table vendedor (
  id_vendedor int auto_increment primary key,
  nome varchar(100) not null,
  login varchar(50) not null unique,
  id_supervisor int null,
  foreign key (id_supervisor) references vendedor (id_vendedor)
);

create table cliente (
  id_cliente int auto_increment primary key,
  nome varchar(100) not null,
  telefone varchar(20)
);

create table atendimento (
  id_atendimento int auto_increment primary key,
  data_hora datetime not null default current_timestamp,
  id_vendedor int not null,
  id_cliente int not null,
  id_veiculo int not null,
  foreign key (id_vendedor) references vendedor (id_vendedor),
  foreign key (id_cliente) references cliente (id_cliente),
  foreign key (id_veiculo) references veiculo (id_veiculo)
);

-- O preco e copiado do produto, para o orcamento nao mudar depois
create table item_atendimento (
  id_item int auto_increment primary key,
  id_atendimento int not null,
  id_produto int not null,
  quantidade tinyint not null default 4 check (quantidade between 1 and 8),
  preco decimal(10,2) not null,
  foreign key (id_atendimento) references atendimento (id_atendimento) on delete cascade,
  foreign key (id_produto) references produto (id_produto)
);

-- 3. ALTER TABLE
-- Motivo: limitar o aro a valores reais de rodas de passeio
alter table produto add constraint ck_produto_aro check (aro between 10 and 24);
-- Motivo: o vendedor precisa acompanhar a etapa de cada atendimento
alter table atendimento add column status enum('aberto','orcado','fechado') not null default 'aberto';

-- 4. Triggers e procedure
delimiter $$

-- RN01: bloqueia produto sem compatibilidade com o veiculo do atendimento
create trigger trg_rn01_compatibilidade before insert on item_atendimento
for each row
begin
  if not exists (select 1 from atendimento a
                 join compatibilidade c on c.id_veiculo = a.id_veiculo
                 where a.id_atendimento = new.id_atendimento
                   and c.id_produto = new.id_produto) then
    signal sqlstate '45000' set message_text = 'RN01: produto sem compatibilidade com o veiculo';
  end if;
end$$

-- RN06: feito por trigger porque o MySQL nao aceita CHECK em coluna auto_increment
create trigger trg_rn06_supervisor before update on vendedor
for each row
begin
  if new.id_supervisor = new.id_vendedor then
    signal sqlstate '45000' set message_text = 'RN06: vendedor nao pode ser supervisor de si mesmo';
  end if;
end$$

-- Lista as rodas e pneus compativeis com um veiculo (modelo e ano)
create procedure sp_recomendar(in p_modelo varchar(60), in p_ano smallint)
begin
  select p.tipo, p.marca, p.modelo, p.medida, p.preco
  from veiculo v
  join compatibilidade c on c.id_veiculo = v.id_veiculo
  join produto p on p.id_produto = c.id_produto
  where v.modelo = p_modelo and v.ano = p_ano
  order by p.tipo, p.preco;
end$$

-- Tenta violar cada regra; o handler mostra o bloqueio sem parar o script
create procedure sp_testes()
begin
  declare teste varchar(60) default '';
  declare msg text;
  declare continue handler for sqlexception
  begin
    get diagnostics condition 1 msg = message_text;
    select concat(teste, ' -> BLOQUEADO: ', msg) as resultado;
  end;

  set teste = 'T1 (RN01) roda incompativel com o Gol';
  insert into item_atendimento (id_atendimento, id_produto, quantidade, preco) values (2, 3, 4, 589.00);
  set teste = 'T2 (RN02) estoque negativo';
  update produto set estoque = -1 where id_produto = 1;
  set teste = 'T3 (RN03) compatibilidade repetida';
  insert into compatibilidade (id_veiculo, id_produto) values (1, 1);
  set teste = 'T4 (RN04) quantidade zero';
  insert into item_atendimento (id_atendimento, id_produto, quantidade, preco) values (2, 4, 0, 389.00);
  set teste = 'T5 (RN05) veiculo inexistente no atendimento';
  insert into atendimento (id_vendedor, id_cliente, id_veiculo) values (2, 1, 99);
  set teste = 'T6 (RN06) vendedor supervisor de si mesmo';
  update vendedor set id_supervisor = id_vendedor where id_vendedor = 2;
end$$

delimiter ;

-- 5. Povoamento
-- Casos de borda: Renegade sem compatibilidade, roda Raptor 18 sem estoque
-- e sem compatibilidade, vendedora sem supervisor, cliente sem atendimento
insert into veiculo (marca, modelo, versao, ano, furacao) values
('Volkswagen', 'Gol', '1.0 MPI', 2020, '4x100'),
('Fiat', 'Argo', 'Drive 1.3', 2021, '4x98'),
('Toyota', 'Corolla', 'XEi 2.0', 2021, '5x114.3'),
('Honda', 'Civic', 'EXL 2.0', 2019, '5x114.3'),
('Jeep', 'Renegade', 'Sport 1.8', 2020, '5x110');

insert into produto (tipo, marca, modelo, aro, medida, preco, estoque) values
('roda', 'Vortex', 'Rally 15', 15, '6J 4x100 ET40', 349.00, 10),
('roda', 'Apex Forge', 'Strike 15', 15, '6J 4x98 ET35', 369.00, 6),
('roda', 'Nitro', 'Edge 16', 16, '7J 5x114.3 ET40', 589.00, 5),
('pneu', 'Roadmax', 'Comfort', 15, '185/65 R15 88H', 389.00, 20),
('pneu', 'Gripton', 'Touring', 16, '205/55 R16 91V', 529.00, 9),
('roda', 'Nitro', 'Raptor 18', 18, '8J 5x114.3 ET45', 899.00, 0);

insert into compatibilidade (id_veiculo, id_produto) values
(1, 1), (2, 2), (3, 3), (4, 3), (1, 4), (2, 4), (3, 5), (4, 5);

insert into vendedor (nome, login, id_supervisor) values ('Ana Pereira', 'ana.pereira', null);
insert into vendedor (nome, login, id_supervisor) values
('Carlos Silva', 'carlos.silva', 1), ('Rafael Moreira', 'rafael.moreira', 1);

insert into cliente (nome, telefone) values
('Marcos Souza', '41988880001'), ('Marina Alves', '41988880002'), ('Paulo Lima', '41988880003');

insert into atendimento (id_vendedor, id_cliente, id_veiculo) values (2, 1, 3), (3, 2, 1);

-- 6. Transacoes
-- COMMIT: o atendimento 1 (Corolla) e montado por inteiro ou nao e montado
start transaction;
insert into item_atendimento (id_atendimento, id_produto, quantidade, preco) values
(1, 3, 4, 589.00), (1, 5, 4, 529.00);
commit;

-- ROLLBACK: testa um reajuste de 10% nas rodas e desfaz, pois nao foi aprovado
start transaction;
update produto set preco = round(preco * 1.10, 2) where tipo = 'roda';
select modelo, preco as preco_com_reajuste from produto where tipo = 'roda';
rollback;
select modelo, preco as preco_apos_rollback from produto where tipo = 'roda';

-- 7. UPDATE e DELETE
-- Chegou reposicao de 5 unidades da roda Raptor 18
update produto set estoque = estoque + 5 where id_produto = 6;
-- O cliente do atendimento 1 recebeu o orcamento
update atendimento set status = 'orcado' where id_atendimento = 1;
-- Cadastro de cliente criado por engano, sem atendimento
delete from cliente where nome = 'Paulo Lima';

-- 8. Consultas
-- C1: quais rodas e pneus servem no Corolla 2021?
call sp_recomendar('Corolla', 2021);

-- C2: quantos produtos compativeis cada veiculo tem?
select v.modelo, v.ano, count(c.id_compatibilidade) as compativeis
from veiculo v left join compatibilidade c on c.id_veiculo = v.id_veiculo
group by v.id_veiculo, v.modelo, v.ano;

-- C3: quem supervisiona cada vendedor? (autorrelacionamento)
select v.nome as vendedor, s.nome as supervisor
from vendedor v left join vendedor s on s.id_vendedor = v.id_supervisor;

-- C4: qual o total do orcamento do atendimento 1?
select sum(quantidade * preco) as total from item_atendimento where id_atendimento = 1;

-- 9. Testes das regras (esperado: 6 linhas BLOQUEADO, de T1 a T6)
call sp_testes();
