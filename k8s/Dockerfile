# The finished static site (site/dist) behind nginx. Build context: site/dist. See README.md.
FROM nginxinc/nginx-unprivileged:1.29.1-alpine
COPY --from=conf default.conf /etc/nginx/conf.d/default.conf
# The files in dist are readable only by their owner, so make nginx (uid 101) the owner.
COPY --chown=101:101 . /usr/share/nginx/html
