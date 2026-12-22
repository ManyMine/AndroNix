# Compatibilidade

## QEMU
- Arquitetura convidada: x86_64.
- Recomendado: 4 GB de RAM, 2 vCPUs ou mais e disco virtual de 16 GB.
- KVM melhora muito o desempenho em hosts Linux com virtualização habilitada.
- Em hosts Windows, instale uma compilação recente do QEMU para Windows.
- Se a tela ficar preta, tente trocar `virtio-vga` por `-vga std` e `-display gtk`.

## Computador físico
- Inicialização depende do firmware BIOS/UEFI e do controlador gráfico.
- Desative Secure Boot se o firmware bloquear o carregador.
- Faça backup e teste pelo modo Live antes de instalar.
- Não instale sobre o disco principal sem entender o particionamento.

## Kernel
A release oficial 8.1-r6 usa kernel LTS 4.19.195. Há também uma imagem alternativa com kernel 4.9, indicada pelo projeto para alguns ambientes VMware.
