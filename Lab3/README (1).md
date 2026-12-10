# Sistema de Filmes — guia de prática DIAW

Aplicação React + Vite e Spring Boot, Java 25, Maven, sem banco de dados. Lista filmes e filtra por gênero. Guia de estudo; consulte durante avaliações somente se autorizado.

## 1. Criar e executar

Spring Initializr (start.spring.io): Maven, Java, Spring Boot 4.0.10, Group `com.example`, Artifact `sistemafilmes`, Jar, Java 25, dependência Spring Web. Extraia o ZIP.

No terminal PowerShell, dentro da pasta que contém `pom.xml`:

```powershell
java -version
.\mvnw.cmd compile
.\mvnw.cmd spring-boot:run
```

Em outro terminal, na pasta principal (fora da pasta Java):

```powershell
npm create vite@latest frontend -- --template react
cd frontend
npm install
npm install react-router-dom
npm run dev
```

Se o Vite já iniciar automaticamente, não execute novamente. Back-end: http://localhost:8080/filmes. Front-end: http://localhost:5173/. Mantenha os dois servidores rodando. Ctrl+C encerra o servidor do terminal selecionado.

## 2. Estrutura e funções

```text
sistemafilmes/
├── sistemafilmes/ (back-end; pode ser chamado backend)
│   ├── .mvn/ e mvnw.cmd       # Maven Wrapper
│   ├── pom.xml                # dependências e configuração Java
│   └── src/main/
│       ├── java/com/example/sistemafilmes/
│       │   ├── SistemafilmesApplication.java # inicia Spring
│       │   ├── model/Filme.java              # atributos dos filmes
│       │   ├── service/FilmeService.java     # dados e regras
│       │   └── controller/FilmeController.java # endpoints HTTP
│       └── resources/application.properties # configuração do servidor
└── frontend/
    ├── public/                 # imagens e arquivos públicos
    ├── package.json            # dependências e scripts npm
    ├── vite.config.js          # configuração Vite
    └── src/
        ├── main.jsx            # inicializa React
        ├── App.jsx             # navegação e rotas
        ├── App.css             # estilos
        ├── index.css           # estilos globais (vazio na prática)
        ├── components/FilmeCard.jsx # card reutilizável
        └── pages/
            ├── Home.jsx        # página inicial
            └── Filmes.jsx      # lista, filtro e busca na API
```

## 3. Back-end: exemplos completos

`model/Filme.java`

```java
package com.example.sistemafilmes.model;
public class Filme {
    private int id;
    private String nome, genero;
    public Filme(int id, String nome, String genero) {
        this.id = id; this.nome = nome; this.genero = genero;
    }
    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getGenero() { return genero; }
}
```

`service/FilmeService.java`

```java
package com.example.sistemafilmes.service;
import com.example.sistemafilmes.model.Filme;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class FilmeService {
    private final List<Filme> filmes = List.of(
        new Filme(1, "Interestelar", "Ficção"),
        new Filme(2, "Jogos Vorazes", "Ação"),
        new Filme(3, "Barbie", "Comédia"),
        new Filme(4, "Duna", "Ficção")
    );
    public List<Filme> listarTodos() { return filmes; }
    public List<Filme> buscarPorGenero(String genero) {
        return filmes.stream().filter(f -> f.getGenero().equalsIgnoreCase(genero)).toList();
    }
}
```

`controller/FilmeController.java`

```java
package com.example.sistemafilmes.controller;
import com.example.sistemafilmes.model.Filme;
import com.example.sistemafilmes.service.FilmeService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/filmes")
public class FilmeController {
    private final FilmeService service;
    public FilmeController(FilmeService service) { this.service = service; }
    @GetMapping
    public List<Filme> listar() { return service.listarTodos(); }
    @GetMapping("/filtrar")
    public List<Filme> filtrar(@RequestParam String genero) {
        return service.buscarPorGenero(genero);
    }
}
```

Teste: `http://localhost:8080/filmes` e `http://localhost:8080/filmes/filtrar?genero=Ficção`.

- `@Service`: registra a classe de lógica no Spring.
- `@RestController`: devolve dados (JSON neste exemplo).
- `@RequestMapping`: endereço base; `@GetMapping`: consulta GET.
- `@RequestParam`: recebe parâmetro da URL; `@CrossOrigin`: autoriza origem do React.
- Na prova, leia os métodos públicos do Service e adapte as chamadas, imports e packages.

## 4. Front-end: exemplos completos

`src/components/FilmeCard.jsx`

```jsx
function FilmeCard({ filme }) {
    return <div className="card"><h2>{filme.nome}</h2><p>{filme.genero}</p><p>{filme.id}</p></div>;
}
export default FilmeCard;
```

`src/pages/Filmes.jsx`

```jsx
import { useState, useEffect } from "react";
import FilmeCard from "../components/FilmeCard";
function Filmes() {
    const [filmes, setFilmes] = useState([]);
    const [genero, setGenero] = useState("");
    useEffect(() => {
        let url = "http://localhost:8080/filmes";
        if (genero !== "") url += "/filtrar?genero=" + encodeURIComponent(genero);
        fetch(url).then(r => {
            if (!r.ok) throw new Error(`HTTP ${r.status}`);
            return r.json();
        }).then(setFilmes).catch(console.error);
    }, [genero]);
    return <div>
        <h1>Sistema de Filmes</h1><p>Consulte os filmes disponíveis.</p>
        <select value={genero} onChange={e => setGenero(e.target.value)}>
            <option value="">Todos</option>
            <option>Ficção</option><option>Ação</option><option>Comédia</option>
        </select>
        <div className="grade-filmes">
            {filmes.map(filme => <FilmeCard key={filme.id} filme={filme} />)}
        </div>
    </div>;
}
export default Filmes;
```

`src/pages/Home.jsx`

```jsx
export default function Home() {
    return <div><h1>Bem-vindo ao Sistema de Filmes</h1><p>Conheça nosso catálogo.</p></div>;
}
```

`src/App.jsx`

```jsx
import { BrowserRouter, Routes, Route, Link } from "react-router-dom";
import Home from "./pages/Home";
import Filmes from "./pages/Filmes";
import "./App.css";
export default function App() {
    return <BrowserRouter>
        <nav><Link to="/">Home</Link> | <Link to="/filmes">Filmes</Link></nav>
        <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/filmes" element={<Filmes />} />
        </Routes>
    </BrowserRouter>;
}
```

`src/App.css` (deixe index.css vazio para esta prática)

```css
body { background: #f4f4f4; color: #222; font-family: Arial, sans-serif; margin: 0; padding: 30px; }
h1 { text-align: center; }
select { padding: 10px; border-radius: 8px; margin-bottom: 20px; }
.grade-filmes { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 20px; }
.card { background: white; border-radius: 10px; padding: 20px; box-shadow: 0 2px 8px #00000015; }
.card h2 { font-size: 20px; }
.card p { color: #666; }
```

## 5. Consulta rápida

| Pedido | Recurso |
|---|---|
| Guardar estado | useState |
| Buscar ao abrir ou mudar filtro | useEffect ([], ou [genero]) |
| Consultar API | fetch(url) |
| Converter resposta JSON | resposta.json() |
| Exibir lista | map() |
| Passar objeto a componente | props: filme={filme} |
| Digitar/selecionar | onChange |
| Clicar | onClick |
| CSS em JSX | className |
| Navegar | Link to, Route path/element |
| Dados locais fornecidos em JS | import da lista ou funções do service |

## 6. Erros e soluções

| Erro | Conferir |
|---|---|
| mvnw.cmd não reconhecido | `dir`: terminal deve estar na pasta com pom.xml e mvnw.cmd |
| cannot find symbol | imports, nome da classe e package; Ctrl+. no VS Code |
| package does not exist | localização do arquivo, package, salvar e compilar |
| 404 | endereço, RequestMapping e GetMapping; testar API separadamente |
| CORS / Failed to fetch | API funcionando? CrossOrigin e porta correta? Reiniciar Java |
| Failed to resolve import | nome do arquivo e caminho: ./ mesma pasta; ../ volta uma pasta |
| Porta ocupada | parar instância anterior ou ajustar porta e URLs |
| Tela vazia | F12 > Console; conferir imports e export default |

## 7. Sem Spring Initializr

Se autorizado, copie de um projeto Spring Boot compatível: `.mvn`, `mvnw`, `mvnw.cmd`, `pom.xml`, `src`. Não copie `target`. Na cópia, retire classes antigas desnecessárias e confira dependências, configuração, classe principal e testes. Rode `.\mvnw.cmd compile`. Não precisa renomear o pacote para funcionar; se renomear, ajuste packages e imports. Se o professor fornecer projeto-base, prefira usá-lo.

## 8. Onde consultar em projetos autorizados

Controller: endpoints; Service: métodos existentes; Model: atributos; App.jsx: rotas; pages: telas e estado; components: props; api.js (quando existir): chamadas HTTP centralizadas; CSS: estilos; pom.xml: dependências Java; package.json: dependências React.

Ordem de trabalho: ler enunciado → organizar arquivos → executar back-end → testar API → executar React → implementar interface → testar integração → estilizar → testar tudo novamente.

Este guia reconstrói o exercício da conversa, com uma pequena melhoria de tratamento de erro no fetch. Não foi executado novamente como projeto completo neste ambiente.
