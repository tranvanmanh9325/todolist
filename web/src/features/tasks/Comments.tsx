import { Trash2 } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { useCommentActions, useComments } from '../../api/hooks';
import { useI18n } from '../../i18n';

export function Comments({ taskId }: { taskId: number }) {
  const { t, language } = useI18n();
  const comments = useComments(taskId);
  const { add, remove } = useCommentActions(taskId);
  const [body, setBody] = useState('');

  function submit(event: FormEvent) {
    event.preventDefault();
    if (body.trim()) add.mutate(body, { onSuccess: () => setBody('') });
  }

  return (
    <section className="comments">
      <h3>{t('task.comments')}</h3>
      <ul>
        {comments.data?.map((comment) => (
          <li key={comment.id}>
            <div>
              <p>{comment.body}</p>
              <time className="muted small">{new Date(comment.createdAt).toLocaleString(language)}</time>
            </div>
            <button type="button" className="icon" aria-label={t('task.delete')} onClick={() => remove.mutate(comment.id)}>
              <Trash2 size={16} />
            </button>
          </li>
        ))}
      </ul>
      <form onSubmit={submit} className="inline-form">
        <input maxLength={2000} value={body} onChange={(e) => setBody(e.target.value)} placeholder={t('task.addComment')} aria-label={t('task.addComment')} />
        <button className="primary" disabled={add.isPending || !body.trim()}>{t('common.save')}</button>
      </form>
    </section>
  );
}
