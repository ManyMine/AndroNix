#!/usr/bin/env python3
"""Inicia a ISO no QEMU e salva boot.png. Uso: boot-screenshot.py imagem.iso"""
import os, socket, subprocess, sys, time
from PIL import Image
accel = ["-enable-kvm", "-cpu", "host"] if os.access("/dev/kvm", os.W_OK) else []
q = subprocess.Popen(["qemu-system-x86_64", *accel, "-m", "4096", "-smp", "2", "-cdrom", sys.argv[1],
    "-vga", "std", "-display", "none", "-monitor", "unix:mon.sock,server,nowait"])
try:
    time.sleep(360)
    if q.poll() is not None:
        sys.exit("QEMU encerrou antes da captura")
    s = socket.socket(socket.AF_UNIX); s.connect("mon.sock")
    s.sendall(b"screendump boot.ppm\n"); time.sleep(5)
    Image.open("boot.ppm").save("boot.png")
finally:
    q.kill()
