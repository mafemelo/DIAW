import { useState } from "react";
import ParticipanteCard from "../components/ParticipanteCard";

import {
    listarNaRoca,
    listarForaDaRoca,
    registrarVoto
} from "../services/votacaoService";



function Votacao() {

    const [mensagem, setMensagem] = useState("");

    const naRoca = listarNaRoca();
    const foraDaRoca = listarForaDaRoca();

    function votar(participante) {
        const votos = registrarVoto(participante.id);

        setMensagem(
            `Você votou em ${participante.nome}.
            Total de votos nele: ${votos[participante.id]}`
        );
    }


    return (
        <div>
            <h1>Votação</h1>

            <p>{mensagem}</p>

            <h2>Na roça</h2>

            <div className="grade-participantes">
                {naRoca.map(p => (
                    <ParticipanteCard
                        key={p.id}
                        participante={p}
                        podeVotar={true}
                        onVotar={() => votar(p)}
                    />
                ))}
            </div>

            <h2>Fora da roça</h2>

            <div className="grade-participantes">
                {foraDaRoca.map(p => (
                    <ParticipanteCard
                        key={p.id}
                        participante={p}
                        podeVotar={false}
                    />
                ))}
            </div>
        </div>
    );
}

export default Votacao;