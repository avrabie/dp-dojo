#!/usr/bin/env bash
# Publishes the current site/dist as a new version:  k8s/deploy.sh 0.2.0
# Needs Docker running, `docker login -u moldovean`, and the SSH tunnel to the cluster.
set -euo pipefail
cd "$(dirname "$0")"
tag="${1:?usage: deploy.sh <new version, such as 0.2.0>}"
[[ "$tag" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || { echo "version must look like 0.2.0" >&2; exit 1; }
image="moldovean/dp-site:$tag"
k() { kubectl --context s4v3 "$@"; }

[ -f ../site/dist/java/NOTICE.txt ] || { echo "site/dist is incomplete: java/NOTICE.txt is missing" >&2; exit 1; }
k get nodes >/dev/null   # stop early when the tunnel is closed
if docker manifest inspect "$image" >/dev/null 2>&1; then echo "$image already exists, pick a new version" >&2; exit 1; fi

# The server is amd64.
docker buildx build --platform linux/amd64 --build-context conf=nginx -f Dockerfile -t "$image" --load ../site/dist
docker push "$image"
sed -i.bak "s/newTag: .*/newTag: $tag/" kustomization.yaml && rm kustomization.yaml.bak
k apply -k .
k -n dp rollout status deployment/site --timeout=120s
