FROM nginx:1.30.8-alpine
LABEL maintainer="信息中心研发组 <>"
 
COPY ./dist/  /usr/share/nginx/html/
RUN chmod -R 777 /usr/share/nginx/html/

RUN chmod -R 777 /etc/nginx/conf.d/default.conf
COPY ./default.conf  /etc/nginx/conf.d/

CMD ["nginx", "-g", "daemon off;"]