@echo off
set ISO=android-x86_64-8.1-r6.iso
set RAM=4096
set CPUS=2
if not exist "%ISO%" (
  echo ISO nao encontrada. Baixe a ISO oficial e coloque-a nesta pasta.
  pause
  exit /b 1
)
if not exist android-data.qcow2 qemu-img create -f qcow2 android-data.qcow2 16G
qemu-system-x86_64.exe -machine q35 -m %RAM% -smp %CPUS% -cpu qemu64 ^
  -boot order=d -cdrom "%ISO%" ^
  -drive file=android-data.qcow2,if=virtio,format=qcow2 ^
  -device virtio-vga -device ich9-intel-hda -device hda-duplex ^
  -netdev user,id=n0 -device virtio-net-pci,netdev=n0 -usb -device usb-tablet
pause
