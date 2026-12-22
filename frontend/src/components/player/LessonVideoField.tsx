"use client";

import { useEffect, useRef } from "react";
import { Form, Input, Typography } from "antd";
import VideoPlayer from "@/components/player/VideoPlayer";

interface LessonVideoFieldProps {
  duration?: number;
  onDurationChange: (duration?: number) => void;
}

/**
 * Campo da URL com prévia do vídeo. A prévia lê a duração, que o backend usa para conferir se o aluno assistiu à aula.
 */
export default function LessonVideoField({ duration, onDurationChange }: LessonVideoFieldProps) {
  const url = Form.useWatch<string | undefined>("urlVideo");

  const playerRef = useRef<HTMLVideoElement>(null);

  // Consulta em vez de esperar o evento do player: ele pode disparar antes de o React registrar o listener,
  // e alguns vídeos só informam a duração depois do play
  useEffect(() => {
    if (!url || duration) return;

    const timer = setInterval(() => {
      const seconds = Math.floor(playerRef.current?.duration ?? 0);
      if (seconds > 0) onDurationChange(seconds);
    }, 500);
    return () => clearInterval(timer);
  }, [url, duration, onDurationChange]);

  return (
    <>
      <Form.Item
        name="urlVideo"
        label="URL do Vídeo (YouTube)"
        rules={[
          { required: true, message: "Por favor, insira a URL do vídeo!" },
          { type: "url", message: "Por favor, insira uma URL válida!" },
        ]}
      >
        <Input
          placeholder="https://www.youtube.com/watch?v=..."
          size="large"
          onChange={() => onDurationChange(undefined)}
        />
      </Form.Item>

      {url && (
        <Form.Item>
          <div style={{ position: "relative", width: "100%", maxWidth: 480, aspectRatio: "16 / 9" }}>
            <VideoPlayer
              key={url}
              ref={playerRef}
              src={url}
              width="100%"
              height="100%"
              controls
            />
          </div>
          <Typography.Text type={duration ? "secondary" : "warning"}>
            {duration
              ? `Duração: ${Math.floor(duration / 60)} min ${duration % 60} s`
              : "Duração ainda não lida. Espere a prévia carregar ou dê play nela antes de salvar."}
          </Typography.Text>
        </Form.Item>
      )}
    </>
  );
}
