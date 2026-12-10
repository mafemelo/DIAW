# DIAW — Consulta rápida

Exemplos genéricos para adaptar ao enunciado. Use somente materiais autorizados na prova.

## 1. Comandos

```powershell
npm create vite@latest frontend -- --template react
cd frontend
npm install
npm install react-router-dom react-icons
npm run dev
```
Spring Boot: no terminal da pasta que contém `pom.xml`:
```powershell
.\mvnw.cmd spring-boot:run
```
React: localhost:5173 | Java: localhost:8080 (portas padrão).

## 2. Onde colocar cada coisa

| Arquivo/pasta | Função |
|---|---|
| src/App.jsx | Importar componentes e definir rotas |
| src/components/ | Cards, Header, Footer |
| src/pages/ | Páginas completas |
| src/data/ | Listas de objetos fornecidas |
| src/services/ | Funções prontas e regras |
| src/api.js | Requisições ao Java |
| src/App.css | Estilização |
| public/ | Imagens e arquivos estáticos |
| model/ (Java) | Atributos dos objetos |
| service/ (Java) | Regras e funções |
| controller/ (Java) | Endereços da API |
| repository/ (Java) | Acesso ao banco |

## 3. Criar e chamar componente

**components/Card.jsx:**
```jsx
function Card({ item }) {
    return <h2>{item.nome}</h2>;
}
export default Card;
```
**App.jsx — import no início; chamada dentro do return:**
```jsx
import Card from "./components/Card";
function App() {
    return <Card item={{ nome: "Maria" }} />;
}
export default App;
```
Troque Card, item e nome pelos nomes do enunciado.

## 4. Imports (no início do arquivo)

```jsx
import Header from "./components/Header";
import Home from "./pages/Home";
import "./App.css";
import { useState, useEffect } from "react";
import { listar } from "./services/itemService";
import itens from "./data/itens";
```
`./` = pasta atual. `../` = voltar uma pasta. Dentro de pages, use `../components/Card`. Chaves para exports nomeados; sem chaves para export default.

## 5. Dados e listas

**No início de App.jsx:** `import itens from "./data/itens";`

**Dentro do return:**
```jsx
<div>
    {itens.map(i => (
        <Card key={i.id} item={i} />
    ))}
</div>
```
Sem componente: `<p key={i.id}>{i.nome}</p>`.
Imagem: `<img src={i.foto} alt={i.nome} />`.
Filtro (antes do return): `const ativos = itens.filter(i => i.ativo === true);`
Condição (dentro do return): `{ativo && <p>Ativo</p>}`.

## 6. Estado, botão e input

**Dentro da função, antes do return:**
```jsx
const [nome, setNome] = useState("");
const [votos, setVotos] = useState(0);
const [itens, setItens] = useState([]);
```
**Dentro do return:**
```jsx
<input value={nome} onChange={e => setNome(e.target.value)} />
<button onClick={() => setVotos(votos + 1)}>Votar</button>
<p>{votos}</p>
```
`useState` guarda; `set` atualiza; `onClick` clique; `onChange` alteração.

## 7. Usar Service fornecido (estilo AV2)

Leia os nomes e parâmetros das funções públicas/exportadas antes de escrever.
**Import no início de pages/Votacao.jsx:**
```jsx
import { listarNaRoca, registrarVoto, obterVotos } from "../services/votacaoService";
```
**Antes do return, dentro do componente:**
```jsx
const participantes = listarNaRoca();
const [votos, setVotos] = useState(obterVotos);
```
**Dentro do map no return:**
```jsx
<button onClick={() => setVotos(registrarVoto(p.id))}>Votar</button>
```
Esse botão pressupõe `p` como variável do map. Na AV2, o Service já salva no localStorage.

## 8. Rotas — App.jsx completo

```jsx
import { BrowserRouter, Routes, Route, Link } from "react-router-dom";
import Home from "./pages/Home";
import Filmes from "./pages/Filmes";
import "./App.css";
function App() {
    return (
        <BrowserRouter>
            <Link to="/">Home</Link>
            <Link to="/filmes">Filmes</Link>
            <Routes>
                <Route path="/" element={<Home />} />
                <Route path="/filmes" element={<Filmes />} />
            </Routes>
        </BrowserRouter>
    );
}
export default App;
```
Header com Link/NavLink deve ficar dentro do BrowserRouter. Não duplique BrowserRouter se já estiver no main.jsx.

## 9. Buscar dados do Java

**Página React — imports no início, estado e efeito antes do return:**
```jsx
import { useState, useEffect } from "react";
function Filmes() {
    const [filmes, setFilmes] = useState([]);
    useEffect(() => {
        fetch("http://localhost:8080/filmes")
            .then(r => r.json())
            .then(setFilmes);
    }, []);
    return <div>{filmes.map(f => <p key={f.id}>{f.nome}</p>)}</div>;
}
export default Filmes;
```
`[]` busca ao montar; `[genero]` busca também quando genero muda.

**Alternativa: src/api.js**
```js
export async function listarFilmes() {
    const r = await fetch("http://localhost:8080/filmes");
    if (!r.ok) throw new Error("Erro na API");
    return r.json();
}
```
Na página: `import { listarFilmes } from "../api";` e dentro do efeito `listarFilmes().then(setFilmes);`.

## 10. Controller Java — modelo para adaptar

**controller/FilmeController.java:** ajuste package e imports ao projeto.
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
    public FilmeController(FilmeService service) {
        this.service = service;
    }
    @GetMapping
    public List<Filme> listar() {
        return service.listarTodos();
    }
    @GetMapping("/filtrar")
    public List<Filme> filtrar(@RequestParam String genero) {
        return service.buscarPorGenero(genero);
    }
}
```
Teste no navegador: `/filmes` e `/filmes/filtrar?genero=Acao` (use um gênero existente).

| Pedido | Anotação |
|---|---|
| Listar | @GetMapping |
| Cadastrar | @PostMapping |
| Editar | @PutMapping |
| Excluir | @DeleteMapping |
| Receber objeto JSON | @RequestBody |
| Receber ID na rota /{id} | @PathVariable |
| Receber filtro ?nome=Ana | @RequestParam |

## 11. CSS rápido

**App.css** (importe no App.jsx):
```css
.grade { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 16px; }
.card { padding: 16px; border-radius: 10px; background: white; color: #222; }
.card img { width: 100%; height: 180px; object-fit: cover; }
button { padding: 10px; cursor: pointer; }
```
No JSX: `<div className="grade">...</div>` e `<div className="card">...</div>`.

## 12. Se der erro

| Erro | Conferir |
|---|---|
| Tela branca | F12 > Console |
| Failed to resolve import | Caminho ./ ou ../ e nome do arquivo |
| Illegal return statement | return dentro da função; chaves |
| is not defined | Import ou variável ausente |
| 404 | URL e @GetMapping |
| Failed to fetch / CORS | Java rodando, porta e @CrossOrigin |
| cannot find symbol | Imports Java e nome dos métodos |

**Ordem:** ler enunciado e README → copiar arquivos → instalar dependências → fazer rodar → listar dados → rotas → ações → CSS → testar.
