FROM ubuntu:22.04

ARG artifactid
ARG version
ENV artifact ${artifactid}-${version}-fat.jar

# Set the location of the verticles
ENV vertical_home /home/mrg

RUN apt-get update && \
    apt-get install -y --quiet openjdk-18-jdk && \
    apt-get install -y --quiet net-tools curl telnet dnsutils sudo curl git htop procps net-tools vim
    
ENV JAVA_OPTS="-Xms1g -Xmx1g"

# Launch the verticle
WORKDIR $vertical_home
COPY target ./ 
RUN mkdir conf
RUN mkdir logs

RUN cd /home/mrg
RUN mkdir csv
RUN chmod a+rwx csv

RUN groupadd -g 1023 mrg \
    && useradd --uid 1023 --gid 1023 --shell /bin/sh --home-dir /home/mrg mrg \
    && echo "mrg ALL=(ALL) NOPASSWD:ALL" >> /etc/sudoers \
    && chown -R mrg:mrg /home/mrg

USER mrg

RUN ls

COPY start.sh .
ENTRYPOINT ["sh", "start.sh"]
