#!/bin/bash

amidi -l

sudo modprobe snd-virmidi midi_devs=1

amidi -l

