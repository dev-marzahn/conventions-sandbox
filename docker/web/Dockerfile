FROM mirror.gcr.io/library/busybox:1.37.0
RUN --mount=type=secret,id=catalog_token,required=true \
    test "$(wc -c </run/secrets/catalog_token)" -eq 64
RUN uname -m >/platform
COPY docker/report-version /usr/local/bin/report-version
COPY docker/web/www /www
EXPOSE 8080
CMD ["sh", "-c", "report-version && exec httpd -f -v -p 8081 -h /www"]
