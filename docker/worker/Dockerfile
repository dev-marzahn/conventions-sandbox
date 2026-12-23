FROM mirror.gcr.io/library/busybox:1.37.0
RUN uname -m >/platform
COPY docker/report-version /usr/local/bin/report-version
CMD ["report-version"]
