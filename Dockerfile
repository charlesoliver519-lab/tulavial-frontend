FROM nginx:alpine
RUN rm -f /etc/nginx/conf.d/default.conf
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
COPY webApp/build/dist/wasmJs/productionExecutable/ /usr/share/nginx/html/
EXPOSE 8080
