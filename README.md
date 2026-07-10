# FIFA Manager Backend

Um backend Spring Boot simples que serve uma interface estática e se conecta a um banco PostgreSQL para gerenciar jogadores.

## Estrutura do projeto

- `pom.xml` — configuração Maven do backend
- `src/main/java/com/example/fifa` — código Java do aplicativo
- `src/main/resources/static` — frontend estático (`index.html`, `style.css`, `script.js`)
- `src/main/resources/application.properties` — configuração local de banco de dados (não comitar credenciais reais)
- `src/main/resources/application.properties.example` — exemplo de configuração segura

## Requisitos

- JDK 17 ou superior
- Maven 3.9+ instalado
- PostgreSQL disponível em `10.24.2.194:5432`
- Banco de dados: `futebol`
- Tabela de teste: `public.jogador`

## Configuração

Não comite dados sensíveis no GitHub.
Use `src/main/resources/application.properties` apenas localmente e mantenha um arquivo de exemplo para o repositório.

Copie `application.properties.example` para `src/main/resources/application.properties` e preencha os valores reais:

```properties
spring.datasource.url=jdbc:postgresql://10.24.2.194:5432/futebol
spring.datasource.username=SEU_USUARIO
spring.datasource.password=SUA_SENHA
```

## Rodando o backend

No terminal, dentro de `c:\Users\gabrielf\Downloads\new work`:

```bash
mvn clean package
mvn spring-boot:run
```

A aplicação será exposta em:

- `http://localhost:8080/`
- `http://localhost:8080/api/health`
- `http://localhost:8080/api/db`
- `http://localhost:8080/api/jogadores`
- `http://localhost:8080/api/jogadores/count`
- `http://localhost:8080/api/jogador`

## Testes rápidos

### Verificar a conexão com o banco

```bash
curl http://localhost:8080/api/db
```

### Listar jogadores

```bash
curl http://localhost:8080/api/jogadores
```

### Criar um jogador

```bash
curl -X POST http://localhost:8080/api/jogador \
  -H "Content-Type: application/json" \
  -d '{"nome":"Gabriel","posicao":"Atacante","altura":"1.80","peso":"75.5","clube_atual":"PSG","data_nascimento":"1998-03-18"}'
```

## Observações

- Mantenha a credencial de banco fora do repositório.
- O arquivo `application.properties` está incluído no `.gitignore` para proteger dados sensíveis.
- Os arquivos estáticos já estão prontos para serem servidos em `src/main/resources/static`.
# fifa_manager
# fifa_manager
