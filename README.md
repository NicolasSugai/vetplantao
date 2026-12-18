# 🐾 VetPlantão

**Controle de internação veterinária, simples e 100% offline.**

Fiz este aplicativo para a minha namorada, que é veterinária, para facilitar a rotina dela nos plantões em clínica: acompanhar os pacientes internados, não perder horário de medicação e passar o plantão sem esquecer de nada.

> Sem internet, sem cadastro, sem complicação. Abriu, lançou, pronto.

## 📥 Baixar

Baixe o APK na página de **[Releases](../../releases/latest)** e instale no Android. Na primeira abertura, permita as notificações para os lembretes de medicação apitarem na hora certa.

## ✨ O que ele faz

- **Pacientes internados** — foto, espécie (cão/gato/outro), raça, peso, tutor e telefone, **baia**, diagnóstico, alergias e fluidoterapia
- **Checklist de admissão automática** — 12 itens pré-programados criados ao cadastrar um novo paciente (pulseira, peso, acesso venoso, sinais vitais, glicemia, fluido, medicações, exames, baia identificada…)
- **Sinais vitais** — FC, FR, temperatura, mucosas, TPC e glicemia, com **alerta automático fora da faixa normal** e histórico de medições
  - Cão: FC 60–140 bpm · FR 10–30 mpm · T° 37,5–39,2 °C
  - Gato: FC 140–220 bpm · FR 20–42 mpm · T° 37,8–39,2 °C
  - Glicemia: 70–150 mg/dL
- **Medicações programadas** — dose, via (IV/IM/SC/VO…) e frequência (4/4h até 24/24h); os **horários são calculados automaticamente** e o celular **notifica na hora da dose**. O botão *"Administrar agora"* registra a aplicação e já agenda a próxima
- **Exames** — agendamento e lançamento de resultado
- **Passagem de plantão** — resumo de todos os internados gerado automaticamente, pronto para **copiar, compartilhar no WhatsApp ou salvar como arquivo .txt**
- **Alta e histórico** de pacientes

## 📱 Tecnologia

- Android nativo em **Java**, sem dependências externas
- Banco de dados local **SQLite** — tudo fica no aparelho, funciona totalmente offline
- Notificações locais para os horários de medicação (reagendadas ao reiniciar o celular)
- APK leve (~29 KB)

## 🔨 Compilar

O `build.sh` compila e assina o APK usando `aapt2`, `javac`, `d8`, `zipalign` e `apksigner` do Android SDK (build-tools 34, plataforma android-34, JDK 17). Ajuste a variável `TC` no script para o caminho do seu toolchain e forneça um `debug.keystore`.

## ⚠️ Aviso

Ferramenta de apoio à rotina clínica. As faixas de referência e lembretes não substituem o julgamento do médico-veterinário responsável pelo paciente.

## 📄 Licença

MIT — use, adapte e compartilhe.

## v0.2
- Abas Internados / Altas (alta, transferência, óbito) com busca e readmissão
- Espécies e raças cadastráveis, incluindo silvestres (catálogos salvos e editáveis)
- Complicações marcáveis com gravidade, em destaque no prontuário e na passagem de plantão
- Cadastro rápido: só o nome é obrigatório; medicamento lança depois
- Layout novo (cards, cores suaves, inputs/seletores modernos) e ícone do app
- Foto tirada na hora pela câmera ou da galeria
- Catálogos reutilizáveis: medicamentos, procedimentos, espécies e raças
- Backup exportar/importar com senha (AES-256-GCM + PBKDF2), tudo local/offline
