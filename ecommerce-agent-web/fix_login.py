with open('src/views/LoginView.vue', 'r', encoding='utf-8') as f:
    content = f.read()

lines = content.split('\n')
lines[50] = '          <span class="brand-text">智购助手</span>'

with open('src/views/LoginView.vue', 'w', encoding='utf-8') as f:
    f.write('\n'.join(lines))

print('Fixed LoginView.vue line 51')
