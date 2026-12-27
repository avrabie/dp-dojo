# Publishing the DP site

The site runs at https://dp.s4v3.net, in the namespace `dp` on the `s4v3` cluster. It is an nginx image with the files from `site/dist`.

## Publish a new version

1. Build the site: `./gradlew site` in `site/`.
2. Open the tunnel and leave it running:

   ```bash
   ssh -N -o ExitOnForwardFailure=yes -o ServerAliveInterval=15 -L 16443:127.0.0.1:6443 root@s4v3.net
   ```

3. With Docker running, publish with a version number that hasn't been used. The current one is `newTag` in `kustomization.yaml`.

   ```bash
   /Users/moldo/code/dp/k8s/deploy.sh 0.2.0
   ```

The script builds the image for the server (amd64), pushes it to Docker Hub as `moldovean/dp-site`, updates `kustomization.yaml`, applies it and waits for the new pod.

To go back to an older version, set `newTag` to it and run `kubectl --context s4v3 apply -k /Users/moldo/code/dp/k8s`.

## What is where

| File | What it holds |
| --- | --- |
| `Dockerfile`, `nginx/default.conf` | The image, caching and security headers. The Run button needs `unsafe-eval` |
| `site.yaml` | The Deployment and Service |
| `edge.yaml` | The Gateway, the routes, the redirect to HTTPS, and the Let's Encrypt issuer |
| `network-policies.yaml` | Only Traefik can reach the pods, and the pods can't open connections |

The Gateway and issuer belong to this namespace, because the cluster-wide issuers answer through job-hunter's Gateway, which serves only `s4v3.net`.

DNS: `dp.s4v3.net` needs an A record to `46.224.228.182` in Cloudflare, set to "DNS only".
