-- =============================================
-- CARGA INICIAL: TRABALHOIMPLEMENTACAO
-- Execute DEPOIS do BdCriar.sql.
-- Usuarios e categorias podem ser reexecutados sem duplicar.
-- As noticias NAO: execute este script uma unica vez
-- (ou recrie o banco com o BdCriar.sql antes de rodar de novo).
-- Todos os dados abaixo sao ficticios, apenas para teste.
-- =============================================

SET NAMES utf8mb4;

USE TrabalhoImplementacao;


-- =============================================
-- USUARIOS
-- Senhas de teste (guardadas como hash BCrypt, custo 12):
--   admin@museu.test          -> Admin@123   (ADMINISTRADOR)
--   editor@museu.test         -> Editor@123  (EDITOR)
--   leitor@museu.test         -> Leitor@123  (LEITOR)
--   leitor.inativo@museu.test -> Leitor@123  (LEITOR, desativado: serve para testar ativar/desativar e login bloqueado)
-- =============================================

INSERT IGNORE INTO usuario (nome, email, senha_hash, perfil, ativo) VALUES
('Administrador do Museu', 'admin@museu.test',
 '$2a$12$WBCJ0K.ng3udLKxnj8EOY.u3xstvtArVgt0y6D0nFXcR/3uAJaD0.', 'ADMINISTRADOR', TRUE),

('Editor do Museu', 'editor@museu.test',
 '$2a$12$5FQSspjPtvbS6Iuu0Gtjbu.a76KBwWfBf5pF2CpAyQdqBMREU6NCW', 'EDITOR', TRUE),

('Leitor de Teste', 'leitor@museu.test',
 '$2a$12$m5jZ1H7Xej3wgjK59BuDzuiDmqVFzk7Ls.BYuEWeQOd6SAVpzIq5e', 'LEITOR', TRUE),

('Leitor Inativo', 'leitor.inativo@museu.test',
 '$2a$12$m5jZ1H7Xej3wgjK59BuDzuiDmqVFzk7Ls.BYuEWeQOd6SAVpzIq5e', 'LEITOR', FALSE);


-- =============================================
-- CATEGORIAS
-- =============================================

INSERT IGNORE INTO categoria (nome) VALUES
('Exposições'),
('Eventos'),
('Acervo'),
('Comunidade'),
('Oficinas');


-- =============================================
-- NOTICIAS
-- Autores: editor@museu.test e admin@museu.test
-- Mistura de situacoes para testar o feed:
--   PUBLICADA (2 em destaque), RASCUNHO (nao aparecem no feed), ARQUIVADA (nao aparece no feed)
-- imagem_capa fica NULL (a tela deve tratar noticia sem imagem)
-- =============================================

INSERT INTO noticia
    (titulo, resumo, texto, imagem_capa, status, destaque, criada_em, publicada_em, categoria_id, usuario_id)
VALUES

-- PUBLICADAS EM DESTAQUE
('Nova exposição celebra a memória e a ancestralidade',
 'Mostra reúne fotografias, objetos e depoimentos sobre a trajetória da cultura afro-brasileira.',
 'A nova exposição convida o público a percorrer histórias de resistência, criatividade e identidade por meio de fotografias, objetos e relatos de moradores. A visitação é gratuita e conta com visitas guiadas para grupos escolares. Este é um texto de exemplo para testar a visualização completa da notícia no feed.',
 NULL, 'PUBLICADA', TRUE, '2026-11-18 09:00:00', '2026-11-20 10:00:00',
 (SELECT id FROM categoria WHERE nome = 'Exposições'),
 (SELECT id FROM usuario WHERE email = 'editor@museu.test')),

('Semana da Consciência Negra tem programação especial',
 'Rodas de conversa, apresentações musicais e feira de artesanato marcam a semana no museu.',
 'Durante toda a semana, o museu recebe rodas de conversa, apresentações musicais e uma feira de artesanato com artistas da comunidade. A programação completa será divulgada nos canais oficiais. Texto de exemplo para testes.',
 NULL, 'PUBLICADA', TRUE, '2026-11-15 14:00:00', '2026-11-17 08:30:00',
 (SELECT id FROM categoria WHERE nome = 'Eventos'),
 (SELECT id FROM usuario WHERE email = 'editor@museu.test')),

-- PUBLICADAS
('Acervo recebe novas doações da comunidade',
 'Famílias entregaram fotografias e objetos que passam a integrar a coleção do museu.',
 'Nas últimas semanas, o museu recebeu doações de fotografias antigas, instrumentos e documentos. Todo o material passará por catalogação e higienização antes de ser exibido ao público. Texto de exemplo para testes.',
 NULL, 'PUBLICADA', FALSE, '2026-11-10 11:00:00', '2026-11-12 09:15:00',
 (SELECT id FROM categoria WHERE nome = 'Acervo'),
 (SELECT id FROM usuario WHERE email = 'editor@museu.test')),

('Moradores participam de encontro sobre a história do bairro',
 'Conversa aberta reuniu moradores para compartilhar lembranças e fortalecer a memória local.',
 'O encontro reuniu moradores de diferentes gerações para compartilhar histórias e registrar lembranças do bairro. As falas serão transcritas e poderão compor o acervo oral do museu. Texto de exemplo para testes.',
 NULL, 'PUBLICADA', FALSE, '2026-11-05 16:00:00', '2026-11-06 10:00:00',
 (SELECT id FROM categoria WHERE nome = 'Comunidade'),
 (SELECT id FROM usuario WHERE email = 'admin@museu.test')),

('Inscrições abertas para oficina de percussão',
 'Atividade gratuita apresenta instrumentos e ritmos tradicionais para iniciantes.',
 'A oficina é voltada a jovens e adultos, não exige experiência prévia e terá vagas limitadas. As inscrições podem ser feitas presencialmente na recepção do museu. Texto de exemplo para testes.',
 NULL, 'PUBLICADA', FALSE, '2026-10-28 10:00:00', '2026-10-30 08:00:00',
 (SELECT id FROM categoria WHERE nome = 'Oficinas'),
 (SELECT id FROM usuario WHERE email = 'editor@museu.test')),

('Exposição itinerante visita escolas da região',
 'Painéis e réplicas de objetos do acervo serão levados a escolas públicas.',
 'A ação leva parte do conteúdo do museu para dentro das salas de aula, acompanhada de material educativo para professores. Texto de exemplo para testes.',
 NULL, 'PUBLICADA', FALSE, '2026-10-20 15:00:00', '2026-10-22 09:00:00',
 (SELECT id FROM categoria WHERE nome = 'Exposições'),
 (SELECT id FROM usuario WHERE email = 'editor@museu.test')),

('Noite cultural reúne música e poesia',
 'Apresentações de artistas locais ocupam o pátio do museu em noite aberta ao público.',
 'A noite cultural terá música ao vivo, leitura de poemas e espaço para novos talentos. A entrada é gratuita. Texto de exemplo para testes.',
 NULL, 'PUBLICADA', FALSE, '2026-10-10 18:00:00', '2026-10-12 12:00:00',
 (SELECT id FROM categoria WHERE nome = 'Eventos'),
 (SELECT id FROM usuario WHERE email = 'admin@museu.test')),

-- RASCUNHOS (nao aparecem no feed)
('Oficina de contação de histórias (rascunho)',
 'Texto ainda em elaboração pela equipe.',
 'Rascunho de exemplo: detalhes da oficina serão definidos.',
 NULL, 'RASCUNHO', FALSE, '2026-11-26 10:00:00', NULL,
 (SELECT id FROM categoria WHERE nome = 'Oficinas'),
 (SELECT id FROM usuario WHERE email = 'editor@museu.test')),

('Restauração de peças do acervo (rascunho)',
 'Pauta em preparação sobre o trabalho de conservação.',
 'Rascunho de exemplo: aguardando informações da equipe de conservação.',
 NULL, 'RASCUNHO', FALSE, '2026-11-27 09:30:00', NULL,
 (SELECT id FROM categoria WHERE nome = 'Acervo'),
 (SELECT id FROM usuario WHERE email = 'editor@museu.test')),

-- ARQUIVADA (nao aparece no feed)
('Feira de artesanato do mês passado',
 'Notícia antiga mantida apenas no arquivo da equipe.',
 'Texto de exemplo de uma notícia já encerrada e arquivada.',
 NULL, 'ARQUIVADA', FALSE, '2026-09-01 10:00:00', '2026-09-03 10:00:00',
 (SELECT id FROM categoria WHERE nome = 'Eventos'),
 (SELECT id FROM usuario WHERE email = 'editor@museu.test'));
