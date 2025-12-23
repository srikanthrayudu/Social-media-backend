#!/bin/bash
# Kubernetes utilities - Check deployment status

set -e

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# Configuration
NAMESPACE="${NAMESPACE:-social-backend-dev}"

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Kubernetes Deployment Status${NC}"
echo -e "${GREEN}Namespace: ${NAMESPACE}${NC}"
echo -e "${GREEN}========================================${NC}"
echo

# Check if namespace exists
if ! kubectl get namespace ${NAMESPACE} &> /dev/null; then
    echo -e "${RED}Namespace ${NAMESPACE} not found${NC}"
    exit 1
fi

# Pods Status
echo -e "${BLUE}=== Pods Status ===${NC}"
kubectl get pods -n ${NAMESPACE} -o wide
echo

# Check for pods not running
NOT_RUNNING=$(kubectl get pods -n ${NAMESPACE} --field-selector=status.phase!=Running --no-headers 2>/dev/null | wc -l)
if [ $NOT_RUNNING -gt 0 ]; then
    echo -e "${YELLOW}Warning: ${NOT_RUNNING} pod(s) not running${NC}"
    kubectl get pods -n ${NAMESPACE} --field-selector=status.phase!=Running
    echo
fi

# Services Status
echo -e "${BLUE}=== Services Status ===${NC}"
kubectl get svc -n ${NAMESPACE}
echo

# Ingress Status
echo -e "${BLUE}=== Ingress Status ===${NC}"
kubectl get ingress -n ${NAMESPACE} 2>/dev/null || echo "No ingress found"
echo

# PVC Status
echo -e "${BLUE}=== Persistent Volume Claims ===${NC}"
kubectl get pvc -n ${NAMESPACE}
echo

# Deployments Status
echo -e "${BLUE}=== Deployments Status ===${NC}"
kubectl get deployments -n ${NAMESPACE}
echo

# StatefulSets Status
echo -e "${BLUE}=== StatefulSets Status ===${NC}"
kubectl get statefulsets -n ${NAMESPACE} 2>/dev/null || echo "No statefulsets found"
echo

# HPA Status
echo -e "${BLUE}=== Horizontal Pod Autoscalers ===${NC}"
kubectl get hpa -n ${NAMESPACE} 2>/dev/null || echo "No HPA found"
echo

# Resource Usage
echo -e "${BLUE}=== Resource Usage (Top Pods) ===${NC}"
kubectl top pods -n ${NAMESPACE} 2>/dev/null || echo "Metrics server not available"
echo

# Recent Events
echo -e "${BLUE}=== Recent Events ===${NC}"
kubectl get events -n ${NAMESPACE} --sort-by='.lastTimestamp' | tail -20
echo

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Status Check Complete${NC}"
echo -e "${GREEN}========================================${NC}"

