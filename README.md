# API O Senhor dos Anéis — projeto de banco de dados

Entrega individual baseada na API REST de personagens da apresentação anterior. O projeto original usava SQLite; **esta cópia** usa PostgreSQL e acrescenta um inventário fictício para demonstrar chave estrangeira e uma operação crítica de transferência. O repositório da entrega é https://github.com/MirnaPenaforte/APISenhorDosAneis . Os dados de teste são inventados para fins didáticos, não afirmações sobre a obra. Autoria acadêmica e revisão final: Mirna Penaforte, com assistência de IA na implementação e redação.

## Estrutura e modelo

- `pom.xml`, `src/main/`: API Java 21 / Spring Boot 4.1.2, Spring Data JPA para personagens, JDBC transacional para transferência, frontend estático herdado.
- `db/00_criar_banco.sql`: cria `lotr_curso` em instalação PostgreSQL de teste.
- `db/01_ddl.sql`: tabelas `personagem` e `inventario`; PK, FK, NOT NULL, UNIQUE e CHECK.
- `db/02_dados.sql`: cinco personagens e cinco itens fictícios; sincroniza sequências.
- `db/03_indices.sql`: dois índices explícitos e `EXPLAIN` antes/depois. A constraint UNIQUE(nome) também gera índice.
- `db/04_permissoes.sql`: papéis `lotr_admin`, `lotr_analista` e `lotr_app`; teste de DELETE negado ao analista.
- `db/05_transacoes.sql`: baixa confirmada por `COMMIT` e simulação de falha por saldo insuficiente revertida por `ROLLBACK`.
- `db/README.md`: explicações e pré-requisitos dos scripts; `API.md`: contrato HTTP; `docs/modelo-e-apresentacao.md`: DER, decisões e roteiro individual; `docs/relatorio-projeto-banco-de-dados.docx.pdf`: PDF editado do relatório no formato do modelo recebido.

`personagem (id PK, nome UNIQUE NOT NULL, idade, vivo NOT NULL, melhor_feito, foto_url)` possui vários itens de `inventario (id_item PK, id_personagem FK NOT NULL, nome_item NOT NULL, quantidade NOT NULL)`. O par `(id_personagem, nome_item)` é único. Idade desconhecida, foto e melhor feito podem ser nulos; idade e quantidade não podem ser negativas. A FK usa `ON DELETE RESTRICT`, então um personagem com item não pode ser excluído sem tratar antes seus itens. Esse comportamento não foi mascarado no CRUD original.

## Executar do zero, somente em ambiente descartável

Pré-requisitos: PostgreSQL 16 para reproduzir a verificação (versões compatíveis podem funcionar), JDK 21+, conexão `psql`, Maven wrapper e permissão para criar banco e roles. **Não executar esses scripts sobre banco real ou banco com dados existentes.** A sequência não é uma migração idempotente; `02` a `05` assumem banco limpo. No diretório raiz:

```sh
psql -X -v ON_ERROR_STOP=1 -d postgres -f db/00_criar_banco.sql
for f in db/0[1-5]_*.sql; do
  psql -X -v ON_ERROR_STOP=1 -d lotr_curso -f "$f" || break
done
```

O operador SQL precisa de `CREATEDB` para 00, `CREATEROLE` e propriedade das tabelas para 04. As roles têm `LOGIN`, **sem senha gravada em Git**; configure autenticação fora do repositório. A aplicação não deve conectar como superusuário: use `lotr_app` com senha fornecida localmente por ambiente e sem acesso ao banco público. Exemplo depois de provisionar a conta:

```sh
export DB_URL='jdbc:postgresql://localhost:5432/lotr_curso'
export DB_USER='lotr_app'
export DB_PASSWORD='[definir localmente; não versionar]'
./mvnw spring-boot:run
```

Para os testes automatizados, use **outro banco descartável** com credenciais de operador capazes de criar/alterar tabelas; os testes inicializam um esquema próprio e apagam seus dados entre casos. Não execute a suíte apontando para banco real ou para a entrega preparada pelos scripts 02–05. `./mvnw test` exige `DB_URL`, `DB_USER` e `DB_PASSWORD` apontando para esse banco descartável. A configuração da aplicação usa `ddl-auto=validate`: o Hibernate confere o esquema, não o cria. O arquivo SQLite original não é migrado automaticamente.

## API e transação

O CRUD de personagem mantém GET/POST/PUT/PATCH/DELETE em `/api/personagem`. A nova rota `POST /api/inventario/{id_item}/transferencias` recebe `{"destinoId":2,"quantidade":3}`. Ela bloqueia os dois personagens em ordem estável, debita com guarda `quantidade >= valor`, credita o item do destino (criando-o se necessário) e confirma tudo numa transação; um erro reverte o débito. Quantidade inválida responde 400, item/personagem ausente 404 e saldo insuficiente 409. **Não há autenticação HTTP**; as roles demonstram segurança no SGBD, não substituem segurança de API. Não expor a aplicação a redes não confiáveis. Consulte `API.md`.

## Índices, plano e reflexão

O índice simples `idx_personagem_vivo` apoia filtro pelo estado do personagem. O composto `idx_inventario_personagem_quantidade` apoia itens disponíveis de um personagem ordenados por quantidade. `EXPLAIN` em `03_indices.sql` mostra os planos; com somente cinco linhas, o otimizador normalmente prefere varredura sequencial. Por isso `enable_seqscan=off` é usado **somente na demonstração**, depois restaurado; isso prova a elegibilidade do índice, não melhora mensurada em produção.

**Qual o impacto de criar índices em excesso?** Índices podem acelerar leituras seletivas, mas ocupam espaço, aumentam custo de INSERT/UPDATE/DELETE e manutenção; devem corresponder a consultas reais e ser medidos com dados representativos. **Por que menor privilégio?** Cada identidade deve receber só operações necessárias: analista apenas SELECT, aplicativo CRUD de personagem e atualização de inventário sem DELETE, administrador com escrita/exclusão. Isso limita erros humanos e danos por credenciais comprometidas. No script, uma tentativa de DELETE do analista captura o erro de permissão `42501` e verifica que as cinco linhas permaneceram.

## Testes e limites

Os scripts foram executados em PostgreSQL 16 descartável; DDL/DML inseriram cinco linhas por tabela, os planos exibiram índices, DELETE do analista foi negado, baixa confirmada deixou quantidade 8 e a tentativa inválida foi revertida para 8. `./mvnw test` passou com 8 testes e 0 falhas contra o esquema PostgreSQL real nesse ambiente, incluindo transferência e rollback. O container de verificação foi removido. Os testes de API HTTP usam MockMvc; não constituem implantação em produção. A interface estática foi herdada, não ganhou tela de inventário. Não há migração de dados SQLite, política de backup, autenticação HTTP, autorização por usuário final ou homologação de carga/concorrência. Validar apresentação e autoria acadêmica antes da submissão.
