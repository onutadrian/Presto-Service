# menteno-devops


## Development server


```
ansible-playbook -i inventory.ini playbook.yml --limit development
```


## Production server
```
ansible-playbook -i inventory.ini playbook.yml --limit production
```