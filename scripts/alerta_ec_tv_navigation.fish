#!/usr/bin/env fish
# Wrapper para ejecutar la navegación acotada desde Fish.
exec bash (path resolve (dirname (status filename))/alerta_ec_tv_navigation.sh) $argv
