// Attendere che il documento sia pronto
document.addEventListener('DOMContentLoaded', function () {
    // Selezioniamo il bottone "Fai clic per un saluto!"
    const greetButton = document.getElementById('greetButton');

    // Aggiungiamo un evento di click sul bottone
    greetButton.addEventListener('click', function () {
        // Mostriamo un messaggio di saluto
        alert('Ciao, benvenuto nel nostro sito!');
    });
});
