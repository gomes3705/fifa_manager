document.addEventListener('DOMContentLoaded', () => {
  const animatedElements = document.querySelectorAll('[data-anim]');

  const observer = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add('anim-active');
          observer.unobserve(entry.target);
        }
      });
    },
    { threshold: 0.2 }
  );

  animatedElements.forEach((element) => observer.observe(element));

  const typewriter = document.querySelector('.js-typewriter');
  if (typewriter) {
    const phrases = typewriter.dataset.text ? typewriter.dataset.text.split('|') : ['Bem-vindo', 'Sua aplicação dinâmica'];
    let phraseIndex = 0;
    let charIndex = 0;
    let isDeleting = false;

    const type = () => {
      const current = phrases[phraseIndex];
      if (!isDeleting) {
        typewriter.textContent = current.slice(0, charIndex + 1);
        charIndex += 1;
      } else {
        typewriter.textContent = current.slice(0, charIndex - 1);
        charIndex -= 1;
      }

      if (!isDeleting && charIndex === current.length) {
        isDeleting = true;
        setTimeout(type, 900);
      } else if (isDeleting && charIndex === 0) {
        isDeleting = false;
        phraseIndex = (phraseIndex + 1) % phrases.length;
        setTimeout(type, 300);
      } else {
        setTimeout(type, isDeleting ? 50 : 120);
      }
    };

    type();
  }

  const interactiveButtons = document.querySelectorAll('.btn-animate');
  interactiveButtons.forEach((button) => {
    button.addEventListener('mouseenter', () => button.classList.add('btn-hover'));
    button.addEventListener('mouseleave', () => button.classList.remove('btn-hover'));
    button.addEventListener('click', (event) => {
      const ripple = document.createElement('span');
      ripple.className = 'ripple';
      const rect = button.getBoundingClientRect();
      ripple.style.left = `${event.clientX - rect.left}px`;
      ripple.style.top = `${event.clientY - rect.top}px`;
      button.appendChild(ripple);
      setTimeout(() => ripple.remove(), 600);
    });
  });

  const counters = document.querySelectorAll('[data-count]');
  const counterObserver = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          const counter = entry.target;
          const targetValue = Number(counter.dataset.count) || 0;
          let currentValue = 0;
          const increment = Math.max(1, Math.floor(targetValue / 120));

          const updateCounter = () => {
            currentValue += increment;
            if (currentValue >= targetValue) {
              counter.textContent = targetValue;
            } else {
              counter.textContent = currentValue;
              requestAnimationFrame(updateCounter);
            }
          };

          updateCounter();
          counterObserver.unobserve(counter);
        }
      });
    },
    { threshold: 0.3 }
  );

  counters.forEach((counter) => counterObserver.observe(counter));

  const jogadorForm = document.getElementById('jogador-form');
  const playerMessage = document.getElementById('player-message');
  const jogadoresList = document.getElementById('jogadores-list');

  const showMessage = (text, type = 'success') => {
    playerMessage.textContent = text;
    playerMessage.className = `message-box ${type}`;
  };

  const renderJogadores = (items) => {
    if (!items || items.length === 0) {
      jogadoresList.innerHTML = '<div class="player-item">Nenhum jogador cadastrado ainda.</div>';
      return;
    }

    jogadoresList.innerHTML = items
      .map((item) => `
        <div class="player-item">
          <strong>${item.nome} (${item.posicao || 'N/A'})</strong>
          <span>Altura: ${item.altura ?? 'N/A'} m · Peso: ${item.peso ?? 'N/A'} kg</span>
          <span>Clube: ${item.clube_atual || 'Não informado'}</span>
          <span>Data de nascimento: ${item.data_nascimento || 'N/A'}</span>
        </div>`)
      .join('');
  };

  const loadJogadores = async () => {
    try {
      const response = await fetch('/api/jogadores');
      const results = await response.json().catch(() => null);

      if (!response.ok) {
        const message = results?.message || results?.error || 'Falha ao carregar jogadores.';
        throw new Error(message);
      }

      if (!Array.isArray(results)) {
        const message = results?.message || results?.error || 'Resposta inválida do servidor.';
        throw new Error(message);
      }

      renderJogadores(results);
    } catch (error) {
      showMessage(error.message || 'Não foi possível carregar a lista de jogadores.', 'error');
      jogadoresList.innerHTML = '<div class="player-item">Erro ao buscar jogadores.</div>';
    }
  };

  if (jogadorForm) {
    jogadorForm.addEventListener('submit', async (event) => {
      event.preventDefault();
      const formData = new FormData(jogadorForm);
      const payload = {
        nome: formData.get('nome'),
        posicao: formData.get('posicao'),
        altura: formData.get('altura'),
        peso: formData.get('peso'),
        clube_atual: formData.get('clube_atual'),
        data_nascimento: formData.get('data_nascimento') || null
      };

      try {
        const response = await fetch('/api/jogador', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(payload)
        });

        const result = await response.json().catch(() => null);

        if (!response.ok) {
          const message = result?.message || result?.error || 'Falha ao salvar jogador.';
          throw new Error(message);
        }

        showMessage(`Jogador salvo com sucesso! ID: ${result.id_jogador || '---'}`, 'success');
        jogadorForm.reset();
        loadJogadores();
      } catch (error) {
        showMessage(error.message || 'Erro ao salvar jogador. Confirme os dados e tente novamente.', 'error');
      }
    });
  }

  loadJogadores();
});