# Android Oreo x86_64 — Projeto de inicialização

Este pacote prepara o ambiente para executar Android Oreo em computadores x86_64 e QEMU.

## Importante sobre a versão
O projeto Android-x86 publicou uma versão Oreo x86_64 estável baseada no **Android 8.1.0 (Oreo MR1), release 8.1-r6**, não uma ISO x86_64 oficial do Android 8.0. Portanto, o pacote não falsifica a versão: a ISO recomendada é Android-x86 8.1-r6.

- ISO oficial: https://sourceforge.net/projects/android-x86/files/Release%208.1/android-x86_64-8.1-r6.iso/download
- Página de lançamento e SHA-1: https://www.android-x86.org/releases/releasenote-8-1-r6
- Código-fonte e instruções: https://www.android-x86.org/source

SHA-1 publicado: `c008d02f1001d6d3104a985d410b7538521646b0`

## Conteúdo
- `scripts/download-iso.sh`: baixa a ISO oficial e valida SHA-1.
- `scripts/run-qemu.sh`: inicia a ISO no QEMU com aceleração KVM quando disponível.
- `scripts/run-qemu-windows.bat`: exemplo de inicialização no Windows com QEMU instalado.
- `scripts/build-from-source.sh`: sincroniza e compila o código-fonte Android-x86 Oreo 8.1-r6.
- `scripts/write-usb-linux.sh`: grava a ISO em USB (apaga o dispositivo escolhido).
- `docs/COMPATIBILITY.md`: observações de compatibilidade e limitações.

## Início rápido — Linux
```bash
chmod +x scripts/*.sh
./scripts/download-iso.sh
./scripts/run-qemu.sh
```

Para executar no computador físico, crie um pendrive inicializável usando Rufus no Windows ou `scripts/write-usb-linux.sh` no Linux. Faça backup: a gravação apaga o dispositivo USB escolhido.

## QEMU
O script usa 4 GB de RAM e 2 CPUs por padrão. Ajuste as variáveis `RAM` e `CPUS`:
```bash
RAM=6144 CPUS=4 ./scripts/run-qemu.sh
```
Para persistência, o script cria `android-data.qcow2` e conecta como disco de dados. A instalação do Android no disco virtual deve ser feita pelo instalador do próprio Android-x86.

## Compilar a partir do código-fonte
A compilação completa é pesada e deve ser feita em Linux x86_64 com bastante espaço livre (recomendável 250 GB ou mais), RAM e toolchain compatível com a época do projeto. Consulte a documentação oficial antes de iniciar.
```bash
./scripts/build-from-source.sh
```

## Limitações
- Android-x86 8.1-r6 é legado e não recebe atualizações de segurança atuais.
- Wi-Fi, áudio, GPU e suspensão no PC físico dependem do hardware e dos drivers disponíveis.
- Em QEMU, use vídeo `std` ou `virtio-vga` conforme o resultado no seu host; áudio depende do backend instalado.
- Google Play Services não é garantido nesta distribuição.


## Oreo Ultimate: gerar a ISO
1. Envie esta pasta (com `.github`) para a raiz de um repositório no GitHub.
2. Abra **Actions → Build Android Oreo Ultimate ISO → Run workflow**.
3. Baixe o artifact `oreo-ultimate-iso` (ISO + SHA-256).
4. QEMU: `ISO=oreo-ultimate-x86_64.iso ./scripts/run-qemu.sh`

A ISO é a oficial 8.1-r6 remasterizada: launcher em `/system/priv-app`, launchers originais removidos e nova bootanimation. O kernel e os demais componentes são os originais.

### Instalar (QEMU ou PC)
Use a opção de instalação do menu de boot do Android-x86. Faça backup antes e confira a partição escolhida; não formate partições com dados. No QEMU, após instalar, troque `-boot order=d` por `-boot order=c`.

### Arquivos e teste de boot
O app **Arquivos** faz parte do mesmo APK. Toque e segure para selecionar vários itens. O artifact `captura-de-boot` mostra a tela do QEMU após 6 minutos; confira a imagem, pois o workflow não a avalia.

### Pendente
Central de notificações, configurações próprias, pastas, atalhos, ajustes de kernel e testes de boot, áudio, rede e persistência.
