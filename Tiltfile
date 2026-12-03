allow_k8s_contexts('polar')
custom_build(
    'catalog-service',
    'ref=catalog-service:dev-$(date +%s%N) && ./gradlew bootBuildImage --imageName "$ref" && minikube -p polar image load "$ref" && printf "%s" "$ref" > .tilt-image-ref',
    deps=['build.gradle', 'src'],
    outputs_image_ref_to='.tilt-image-ref',
    disable_push=True,
)
k8s_yaml(['k8s/deployment.yml', 'k8s/service.yml'])
k8s_resource('catalog-service', port_forwards=['9001:9001'])
