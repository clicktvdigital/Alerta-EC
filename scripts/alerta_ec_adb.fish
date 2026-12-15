#!/usr/bin/env fish
# Wrapper para ejecutar el diagnóstico seguro desde Fish.
exec bash (path resolve (dirname (status filename))/alerta_ec_adb.sh) $argv
