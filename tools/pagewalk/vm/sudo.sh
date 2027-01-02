# sourced: sudo with the password program SUDO_ASKPASS, if set (a script that prints the password), for runs without a terminal
sudo() { command sudo ${SUDO_ASKPASS:+-A} "$@"; }
