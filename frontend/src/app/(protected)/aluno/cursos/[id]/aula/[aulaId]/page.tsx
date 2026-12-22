
"use client";

import { useState, useEffect, useRef } from "react";
import { Typography, Button, List, Spin, App, Breadcrumb } from "antd";
import { CheckCircleOutlined, LeftOutlined, RightOutlined } from "@ant-design/icons";
import { useParams, useRouter } from "next/navigation";
import Link from "next/link";
import VideoPlayer from "@/components/player/VideoPlayer"; 
import styles from "./page.module.css";
import { ApiError } from "@/services/api";
import { getCourseDetails, CourseDetails, LessonSummary } from "@/services/courseService"; 
import { markLessonProgress, sendWatchTime, getLessonDetails, LessonDetails } from "@/services/lessonService"; 

const { Title, Paragraph, Text } = Typography;

const REPORT_INTERVAL_MS = 15000;
// Ao chegar aos 80%, envia logo para a aula concluir sem espera
const FINAL_REPORT_INTERVAL_MS = 2000;

export default function AulaPage() {
  const { message } = App.useApp();
  const [course, setCourse] = useState<CourseDetails | null>(null);
  const [currentLesson, setCurrentLesson] = useState<LessonDetails | null>(null);
  const [loading, setLoading] = useState(true);
  const [canMarkAsComplete, setCanMarkAsComplete] = useState(false);
  
  
  const secondsWatchedRef = useRef(0); 
  const lastProcessedSecondRef = useRef(0);
  
  const totalDurationRef = useRef(0);
  const lastReportAtRef = useRef(0);
  const activeLessonRef = useRef("");
  
  const params = useParams();
  const router = useRouter();
  
  const courseId = params.id as string;
  const aulaId = params.aulaId as string;

  useEffect(() => {
    if (!aulaId || !courseId) return;

    const fetchData = async () => {
      setLoading(true);

      secondsWatchedRef.current = 0; 
      lastProcessedSecondRef.current = 0;
      totalDurationRef.current = 0;
      lastReportAtRef.current = 0;
      activeLessonRef.current = aulaId;
      
      setCanMarkAsComplete(false);

      try {
        const [courseData, lessonData] = await Promise.all([
          getCourseDetails(courseId),
          getLessonDetails(courseId, aulaId)
        ]);

        const lessonFromCourseList = courseData.aulas?.find(a => a.id.toString() === aulaId);
        const isCompleted = lessonFromCourseList?.concluido || false;
        
        setCanMarkAsComplete(isCompleted || !!lessonFromCourseList?.assistida);

        const completeLessonData = { ...lessonData, concluido: isCompleted };
        
        if (courseData.aulas) {
          courseData.aulas.sort((a, b) => a.ordemAula - b.ordemAula);
        }
        
        setCourse(courseData);
        setCurrentLesson(completeLessonData);
      } catch (error) {
        console.error("Erro ao carregar dados da aula:", error);
        message.error("Não foi possível carregar os dados desta aula.");
        router.push(`/aluno/cursos/${courseId}`);
      } finally {
        setLoading(false);
      }
    };
    
    fetchData();
  }, [aulaId, courseId, message, router]);

  const updateLessonStatus = (lessonId: number, concluido: boolean) => {
    setCurrentLesson(prev => prev?.id === lessonId ? { ...prev, concluido } : prev);
    setCourse(prev => prev && {
      ...prev,
      aulas: prev.aulas.map(aula => aula.id === lessonId ? { ...aula, concluido } : aula),
    });
  };

  const handleMarkAsComplete = async () => {
    if (!course?.inscricaoInfo || !currentLesson) return;

    const newStatus = !currentLesson.concluido; 
    
    try {
      await markLessonProgress(course.inscricaoInfo.inscricaoId, currentLesson.id, newStatus);
      
      message.success(`Aula marcada como ${newStatus ? 'concluída' : 'não concluída'}!`);

      updateLessonStatus(currentLesson.id, newStatus);
    } catch (error) {
      console.error("Erro ao atualizar progresso:", error);
      message.error(error instanceof ApiError ? error.message : "Não foi possível atualizar o progresso da aula.");
    }
  };

  const reportWatchTime = async () => {
    if (!course?.inscricaoInfo || !currentLesson || canMarkAsComplete) return;

    lastReportAtRef.current = Date.now();
    try {
      const progress = await sendWatchTime(
        course.inscricaoInfo.inscricaoId,
        currentLesson.id,
        secondsWatchedRef.current,
        totalDurationRef.current || undefined
      );

      // O aluno pode ter trocado de aula enquanto a resposta não chegava
      if (progress.assistida && activeLessonRef.current === String(currentLesson.id)) {
        setCanMarkAsComplete(true);
        updateLessonStatus(currentLesson.id, progress.concluido);
        message.success({ key: "aula-concluida", content: "Aula concluída!" });
      }
    } catch (error) {
      // O próximo envio leva o total de novo, então uma falha isolada não perde tempo assistido
      console.error("Erro ao registrar o tempo assistido:", error);
    }
  };

  const handleDuration = (duration: number) => {
    if (duration > 0) totalDurationRef.current = Math.floor(duration);
  };


  const handleProgress = (state: { playedSeconds: number }) => {
    const currentSecond = Math.floor(state.playedSeconds);
    

    if (currentSecond === lastProcessedSecondRef.current) {
        return;
    }
    
    
    if (currentSecond < lastProcessedSecondRef.current) {
        lastProcessedSecondRef.current = currentSecond;
        return;
    }

    if (currentSecond > lastProcessedSecondRef.current) {
        

        const difference = currentSecond - lastProcessedSecondRef.current;
        
        
        if (difference <= 2) { 
           
            secondsWatchedRef.current += difference;
        } 
        
        lastProcessedSecondRef.current = currentSecond;
    }
    
    
    const reachedMinimum = totalDurationRef.current > 0 && secondsWatchedRef.current >= totalDurationRef.current * 0.8;
    const interval = reachedMinimum ? FINAL_REPORT_INTERVAL_MS : REPORT_INTERVAL_MS;
    if (Date.now() - lastReportAtRef.current >= interval) {
      reportWatchTime();
    }
  };

  const handleEnded = () => {
    const totalDuration = totalDurationRef.current;
    if (secondsWatchedRef.current < totalDuration) {
        if (totalDuration - secondsWatchedRef.current <= 2) {
           secondsWatchedRef.current = totalDuration;
        }
    }
    
    reportWatchTime();
  };

  if (loading || !course || !currentLesson) {
    return <div className={styles.wrapper}><Spin size="large" /></div>;
  }
  
  const isButtonDisabled = !canMarkAsComplete && !currentLesson.concluido;
  const currentIndex = course.aulas.findIndex(l => l.id === currentLesson.id);
  const prevLesson = currentIndex > 0 ? course.aulas[currentIndex - 1] : null;
  const nextLesson = currentIndex < course.aulas.length - 1 ? course.aulas[currentIndex + 1] : null;

  return (
    <div className={styles.wrapper}>
      <Breadcrumb
        items={[
          { title: <Link href="/aluno/cursos">Catálogo de Cursos</Link> },
          { title: <Link href={`/aluno/cursos/${course.id}`}>{course.nome}</Link> },
          { title: currentLesson.titulo },
        ]}
      />
      <div className={styles.playerLayout}>
        <div className={styles.videoContent}>
          <div className={styles.playerWrapper}>
            {currentLesson.urlVideo ? (
              <VideoPlayer
                className={styles.reactPlayer}
                src={currentLesson.urlVideo}
                width="100%"
                height="100%"
                controls={true}
                // rel=0: sugestões só do mesmo canal; iv_load_policy=3: sem anotações/cards
                config={{ youtube: { rel: 0, iv_load_policy: 3 } }}
                onLoadedMetadata={(e) => handleDuration((e.currentTarget as HTMLVideoElement).duration)}
                onTimeUpdate={(e: React.SyntheticEvent<HTMLVideoElement>) => {
                  const video = e.currentTarget as HTMLVideoElement;
                  handleDuration(video.duration);
                  handleProgress({ playedSeconds: video.currentTime });
                }}
                onPlay={reportWatchTime}
                onPause={reportWatchTime}
                onEnded={handleEnded}
              />
            ) : (
              <div className={styles.noVideo}>
                  <Text>Vídeo não disponível para esta aula.</Text>
              </div>
            )}
          </div>
          <header className={styles.lessonHeader}>
            <Title level={3}>{currentLesson.titulo}</Title>
            {course.inscricaoInfo?.estaInscrito && (
              <Button
                type={currentLesson.concluido ? "default" : "primary"}
                icon={<CheckCircleOutlined />}
                onClick={handleMarkAsComplete}
                disabled={isButtonDisabled}
              >
                {currentLesson.concluido ? "Desmarcar como concluída" : "Marcar como concluída"}
              </Button>
            )}
          </header>
          <Paragraph className={styles.lessonDescription}>
            {currentLesson.descricao}
          </Paragraph>
        </div>
        <aside className={styles.playlistSidebar}>
          <Title level={4}>Aulas do Curso</Title>
          <List
            dataSource={course.aulas}
            renderItem={(item: LessonSummary) => (
              <List.Item className={item.id === currentLesson.id ? styles.activeLesson : ''}>
                <Link href={`/aluno/cursos/${course?.id}/aula/${item.id}`} className={styles.lessonLink}>
                  <Text>{item.ordemAula}. {item.titulo}</Text>
                  {item.concluido && <CheckCircleOutlined className={styles.checkIcon} />}
                </Link>
              </List.Item>
            )}
          />
          <div className={styles.navigationButtons}>
            {prevLesson && (
              <Link href={`/aluno/cursos/${course?.id}/aula/${prevLesson.id}`}>
                <Button icon={<LeftOutlined />}>Aula Anterior</Button>
              </Link>
            )}
            {nextLesson && (
              <Link href={`/aluno/cursos/${course?.id}/aula/${nextLesson.id}`}>
                <Button icon={<RightOutlined />}>Próxima Aula</Button>
              </Link>
            )}
          </div>
        </aside>
      </div>
    </div>
  );
}