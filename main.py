import torch
import argparse
import os
from sentence_transformers import SentenceTransformer, util
from datasets import load_dataset
from transformers import AutoModelForCausalLM, AutoTokenizer
import sys
import io
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

def main():
    # 아규먼트 파서 설정
    parser = argparse.ArgumentParser(description='RAG 기반 질의응답 시스템')

    # 기본 경로 설정 (현재 디렉토리 기준)
    default_dataset_path = "./dataset/korean/train_origin.json"

    # 필수 아규먼트를 선택적으로 변경
    parser.add_argument('--retriever_model', type=str, default="./korean-sentence-transformer-finetuned",
                        help='학습된 Retriever 모델 경로')
    parser.add_argument('--dataset_path', type=str, default=default_dataset_path,
                        help=f'지식베이스 데이터 경로 (JSON 파일, 기본값: {default_dataset_path})')
    parser.add_argument('--generator_model', type=str, default="EleutherAI/polyglot-ko-1.3b",
                        help='Generator 모델 이름 (Hugging Face)')

    # 선택적 아규먼트
    parser.add_argument('--similarity_threshold', type=float, default=0.98,
                        help='높은 유사도 기준값 (이 값보다 높으면 LLM 생성 건너뜀)')
    parser.add_argument('--top_k', type=int, default=3,
                        help='검색할 상위 문서 수')
    parser.add_argument('--max_new_tokens', type=int, default=200,
                        help='생성할 최대 토큰 수')
    parser.add_argument('--temperature', type=float, default=0.5,
                        help='생성 온도 (높을수록 다양한 답변)')
    parser.add_argument('--load_8bit', action='store_true',
                        help='8비트 양자화 사용 (메모리 절약)')
    parser.add_argument('--verbose', action='store_true',
                        help='상세 출력 모드 활성화')

    # 사용자 질문 (위치 인자)
    parser.add_argument('query', type=str, nargs='*', default=None,
                        help='사용자 질문 (제공되지 않으면 대화형 모드로 실행)')

    # 아규먼트 파싱
    args = parser.parse_args()

    # 매개변수 설정
    retriever_model_path = args.retriever_model
    dataset_path = args.dataset_path
    generator_model_name = args.generator_model
    HIGH_SIMILARITY_THRESHOLD = args.similarity_threshold
    top_k = args.top_k
    max_new_tokens = args.max_new_tokens
    temperature = args.temperature
    load_8bit = args.load_8bit
    verbose = args.verbose

    # 사용자 질문 처리 (여러 단어가 공백으로 구분된 경우 하나의 문자열로 결합)
    user_query = ' '.join(args.query) if args.query else None

    try:
        # 데이터셋 파일 존재 확인
        if not os.path.exists(dataset_path):
            if verbose:
                print(f"오류: 지정된 데이터셋 파일이 존재하지 않습니다: {dataset_path}")
                print("올바른 경로를 --dataset_path 옵션으로 지정해주세요.")
            else:
                print("오류: 데이터셋 파일이 존재하지 않습니다.")
            return

        # 1. Retriever 모델 로드 (Sentence Transformer)
        if verbose:
            print(f"Retriever 모델 로드 중: {retriever_model_path}")
        retriever = SentenceTransformer(retriever_model_path)
        if verbose:
            print("Retriever 모델 로드 완료!")

        # 2. Generator 모델 로드 (오픈 액세스 LLM)
        if verbose:
            print(f"Generator 모델 로드 중: {generator_model_name}")
        generator_tokenizer = AutoTokenizer.from_pretrained(generator_model_name)

        generator_model = AutoModelForCausalLM.from_pretrained(
            generator_model_name,
            load_in_8bit=load_8bit,  # 8비트 양자화 (메모리 절약)
            device_map="auto"  # 자동 장치 할당
        )
        if verbose:
            print("Generator 모델 로드 완료!")

        # 3. 지식베이스 로드
        if verbose:
            print(f"지식베이스 로드 중: {dataset_path}")
        dataset = load_dataset('json', data_files={'train': dataset_path})

        # 질문과 답변 추출
        questions = [item['instruction'] for item in dataset['train']]
        answers = [item['response'] for item in dataset['train']]
        if verbose:
            print(f"로드된 질문-답변 쌍: {len(questions)}개")

        # 4. 지식베이스 임베딩 생성
        if verbose:
            print("지식베이스 임베딩 생성 중...")
        question_embeddings = retriever.encode(questions, convert_to_tensor=True)
        if verbose:
            print("임베딩 생성 완료!")

        # 명령줄 인자로 질문이 제공되었는지 확인
        if user_query:
            # 단일 질문 처리 - 최종 답변만 출력
            answer = process_query(user_query, retriever, question_embeddings, questions, answers,
                                   generator_model, generator_tokenizer, HIGH_SIMILARITY_THRESHOLD,
                                   top_k, max_new_tokens, temperature, verbose)
            # 최종 답변만 출력
            print(answer)
        else:
            # 대화형 모드
            print("\n=== LLM 기반 RAG 질의응답 테스트 시작 ===")
            print("종료하려면 'q' 또는 'exit'를 입력하세요.\n")

            while True:
                user_query = input("\n질문을 입력하세요: ")

                # 종료 조건 확인
                if user_query.lower() in ['q', 'exit', '종료']:
                    print("프로그램을 종료합니다.")
                    break

                if not user_query.strip():
                    continue

                # 질문 처리
                answer = process_query(user_query, retriever, question_embeddings, questions, answers,
                                       generator_model, generator_tokenizer, HIGH_SIMILARITY_THRESHOLD,
                                       top_k, max_new_tokens, temperature, verbose)
                # 대화형 모드에서는 최종 답변 헤더와 함께 출력
                print("\n=== 최종 답변 ===")
                print(answer)

    except Exception as e:
        if verbose:
            print(f"오류 발생: {str(e)}")
            import traceback
            traceback.print_exc()
        else:
            print(f"오류 발생: {str(e)}")


def process_query(user_query, retriever, question_embeddings, questions, answers,
                  generator_model, generator_tokenizer, HIGH_SIMILARITY_THRESHOLD,
                  top_k, max_new_tokens, temperature, verbose):
    """
    사용자 질문을 처리하는 함수
    """
    # 1단계: 관련 문서 검색 (Retrieval)
    query_embedding = retriever.encode(user_query, convert_to_tensor=True)

    # 코사인 유사도 계산
    cos_scores = util.cos_sim(query_embedding, question_embeddings)[0]

    # 상위 k개의 관련 문서 검색
    top_results = torch.topk(cos_scores, k=min(top_k, len(cos_scores)))

    # 검색 결과 출력 (verbose 모드일 때만)
    if verbose:
        print("\n=== 검색된 관련 문서 ===")

    # 검색된 문서로 컨텍스트 구성
    context = ""
    for i, (score, idx) in enumerate(zip(top_results[0], top_results[1])):
        if verbose:
            print(f"[문서 {i + 1}, 유사도: {score:.4f}]")
            print(f"질문: {questions[idx]}")
            print(f"답변: {answers[idx]}")
            print("-" * 50)

        # 컨텍스트에 추가
        context += f"질문: {questions[idx]}\n답변: {answers[idx]}\n\n"

    # 유사도가 매우 높은 경우 생성 모델 건너뛰고 직접 답변 반환
    best_score = top_results[0][0].item()
    best_idx = top_results[1][0].item()

    if best_score >= HIGH_SIMILARITY_THRESHOLD:
        if verbose:
            print("\n유사도가 매우 높은 질문을 찾았습니다. 검색 결과를 직접 반환합니다.")
        final_answer = answers[best_idx]
        # 최종 답변 반환
        return final_answer

    # 2단계: LLM을 사용한 답변 생성 - 모델에 맞는 프롬프트 형식 사용
    # KoAlpaca 모델용 프롬프트 형식
    prompt = f"""### 명령어:
다음 질문에 대해 주어진 정보만을 사용하여 정확하고 친절하게 답변해주세요.
주어진 정보에 없는 내용은 답변에 포함하지 마세요.

### 입력:
다음은 참고할 수 있는 정보입니다:
{context}

질문: {user_query}

### 응답:
"""

    # 토크나이징 및 생성
    inputs = generator_tokenizer(prompt, return_tensors="pt").to(generator_model.device)

    if verbose:
        print("\nLLM 답변 생성 중...")
    with torch.no_grad():
        outputs = generator_model.generate(
            inputs.input_ids,
            max_new_tokens=max_new_tokens,
            temperature=temperature,
            top_p=0.9,  # 핵 샘플링 파라미터
            top_k=30,  # Top-k 샘플링 파라미터
            do_sample=True,  # 샘플링 활성화
            repetition_penalty=1.2,  # 반복 패널티
            eos_token_id=generator_tokenizer.eos_token_id  # EOS 토큰 지정
        )

    # 생성된 텍스트에서 답변 부분 추출
    generated_text = generator_tokenizer.decode(outputs[0], skip_special_tokens=True)

    # KoAlpaca 모델의 응답 형식에 맞게 답변 추출
    if "### 응답:" in generated_text:
        answer = generated_text.split("### 응답:")[-1].strip()
    else:
        # 응답 형식이 예상과 다른 경우, 프롬프트 부분을 제거하려고 시도
        try:
            answer = generated_text.split(user_query)[-1].strip()
            if answer.startswith("\n\n### 응답:"):
                answer = answer[len("\n\n### 응답:"):].strip()
        except:
            answer = generated_text

    # 유사도 경고 표시 (verbose 모드일 때만)
    if verbose and best_score < 0.5:
        print("\n⚠️ 주의: 검색된 문서와의 유사도가 낮습니다. 답변의 정확도가 떨어질 수 있습니다.")

    # 답변 반환
    return answer


if __name__ == "__main__":
    main()