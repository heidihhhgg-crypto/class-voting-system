import http from './http'

export const loginApi = (data: { username: string; password: string }) =>
  http.post('/auth/login', data)

export const getMeApi = () => http.get('/auth/me')

export const updateUserInfoApi = (data: { avatar?: string; name: string; studentId?: string }) =>
  http.post('/user/updateInfo', data)

export const updatePasswordApi = (data: { oldPassword: string; newPassword: string }) =>
  http.post('/user/updatePassword', data)

export const getMyVotesApi = (params: { pageNum?: number; pageSize?: number }) =>
  http.get('/user/myVotes', { params })

export const getVoteListApi = (params: { classId: number; pageNum?: number; pageSize?: number }) =>
  http.get('/vote/list', { params })

export const getVoteDetailApi = (id: number) => http.get(`/vote/detail/${id}`)

export const submitVoteApi = (voteId: number, itemIds: number[]) =>
  http.post(`/vote/submit/${voteId}`, itemIds)

export const submitVoteWithAntiFraudApi = (
  voteId: number,
  itemIds: number[],
  headers: Record<string, string>
) => http.post(`/vote/submit/${voteId}`, itemIds, { headers })

export const getVoteTokenApi = (voteId: number) => http.get(`/vote/token/${voteId}`)

export const getVoteResultApi = (voteId: number) => http.get(`/vote/result/${voteId}`)

export const getVoteProgressApi = (voteId: number) => http.get(`/vote/progress/${voteId}`)

export const getVoteAnalysisApi = (voteId: number) => http.get(`/vote/analysis/${voteId}`)

export const exportVoteExcelUrl = (voteId: number) => `/api/vote/export/${voteId}`

export const aiReviewVoteApi = (voteId: number) => http.post(`/vote/ai-review/${voteId}`, null)

export const getAiReviewApi = (voteId: number) => http.get(`/vote/ai-review/${voteId}`)

// 学生反馈（后端持久化）
export const submitVoteFeedbackApi = (data: { voteId: number; content: string }) =>
  http.post('/vote/feedback', data)

export const getVoteFeedbackListApi = (params: {
  pageNum?: number
  pageSize?: number
  voteId?: number
}) => http.get('/vote/feedback/list', { params })

export const getVoteFeedbackWordCloudApi = () => http.get('/vote/feedback/wordcloud')

export const deleteVoteFeedbackApi = (id: number) => http.post(`/vote/feedback/delete/${id}`)

// 汇总：历史归档 / 荣誉排名 / 班级大屏
export const getVoteSummaryArchiveApi = () => http.get('/vote/summary/archive')

export const getVoteSummaryHonorRankApi = () => http.get('/vote/summary/honor-rank')

export const getVoteSummaryClassScreenApi = () => http.get('/vote/summary/class-screen')

// 班主任端
export const getTeacherVoteListApi = (params: { pageNum?: number; pageSize?: number }) =>
  http.get('/vote/teacher/list', { params })

export const teacherCreateVoteApi = (data: any) => http.post('/vote/create', data)

export const teacherUpdateVoteApi = (data: any) => http.post('/vote/teacher/update', data)

export const teacherChangeStatusApi = (voteId: number, status: number) =>
  http.post('/vote/teacher/changeStatus', null, { params: { voteId, status } })

export const teacherDeleteVoteApi = (voteId: number) =>
  http.post('/vote/teacher/delete', null, { params: { voteId } })

// 管理员端
export const adminClassListApi = (params: { pageNum?: number; pageSize?: number }) =>
  http.get('/admin/class/list', { params })

export const adminClassCreateApi = (data: any) => http.post('/admin/class/create', data)

export const adminClassUpdateApi = (data: any) => http.post('/admin/class/update', data)

export const adminClassDeleteApi = (id: number) =>
  http.post('/admin/class/delete', null, { params: { id } })

export const adminTeachersApi = () => http.get('/admin/class/teachers')

// 管理员端：全校投票列表
export const adminVoteListApi = (params: { pageNum?: number; pageSize?: number }) =>
  http.get('/vote/admin/list', { params })

// 公告 / 通知
export const noticeListApi = () => http.get('/notice/list')

export const adminNoticeListApi = () => http.get('/admin/notice/list')

export const adminNoticeCreateApi = (data: { title: string; content: string }) =>
  http.post('/admin/notice/create', data)

export const adminNoticeDeleteApi = (id: number) =>
  http.post('/admin/notice/delete', null, { params: { id } })