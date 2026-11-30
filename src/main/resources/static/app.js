
async function carregarDashboard() {
    try {
        const [alunos, professores, planos, matriculas] =
            await Promise.all([
                fetch('/api/alunos').then(r => r.json()),
                fetch('/api/professores').then(r => r.json()),
                fetch('/api/planos').then(r => r.json()),
                fetch('/api/matriculas').then(r => r.json())
            ]);

        document.getElementById('totalAlunos').textContent = alunos.length;
        document.getElementById('totalProfessores').textContent = professores.length;
        document.getElementById('totalPlanos').textContent = planos.length;
        document.getElementById('totalMatriculas').textContent = matriculas.length;

    } catch (erro) {
        console.error('Erro ao carregar os dados:', erro);
    }
}

document.addEventListener('DOMContentLoaded', carregarDashboard);
