#!/usr/bin/env bash
echo "Stopping FraudShield processes..."
pkill -f "fraudshield-backend" || true
pkill -f "vite" || true
echo "Stopped."
