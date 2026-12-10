function ParticipanteCard({ participante, podeVotar, onVotar }) {
    return (
        <div className="participante-card">

            <img src={participante.foto} alt={participante.nome} />

            <h2>{participante.nome}</h2>

            {podeVotar && (
                <button onClick={() => onVotar(participante.id)}>
                    Votar para eliminar
                </button>
            )}

        </div>
    );
}

export default ParticipanteCard;