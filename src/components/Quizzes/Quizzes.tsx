import React, {FC, useEffect, useState} from 'react';
import './Quizzes.css'
import {Paper, Table, TableBody, TableCell, TableFooter, TableHead, TablePagination, TableRow} from "@material-ui/core";
import {GrDocumentPdf, RiFileExcel2Line} from "react-icons/all";
import {connect} from "react-redux";
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {Quiz} from "../../http/httpTypes";
import {getExcel, getPdf, getQuizzes} from "../../http/http";

interface IProps extends StateProps {
}

const Quizzes : FC<IProps> = (props) => {
    const [rows, setRows] = useState<Quiz[]>([])
    const [page, setPage] = useState<number>(0)
    const [nElements, setNElements] = useState<number>(10)
    const [total, setTotal] = useState<number>(0)


    useEffect(() => {
        if(props.token !== '')
                getQuizzes(props.token, page, nElements,'owner',props.user,null,null, props.idiom.idiom).then(
                    response => {
                        setRows(response.data.content)
                        setTotal(response.data.total)
                    }
                )
    }, [page, props.token, nElements])


    const changePageSize = (event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        setNElements(parseInt(event.target.value, 10))
    }

    const changePage = (event: React.MouseEvent<HTMLButtonElement> | null, page: number) => {
        setPage(page)
    }

    const getPdfResult = (id: number, detail: boolean|null) =>{
        if(props.token !== '')
            getPdf(props.token, id, detail, props.idiom.idiom).then(
                response => {
                    let a = document.createElement('a')
                    a.href = response.data
                    a.click()
                },
                err => {
                    props.setFeedback({isOpen: true, type: "error", message: props.idiom.quizzes.error})
                    console.log(err)
                }
            )
    }

    const getExcelResult = (id: number) =>{
        if(props.token !== '')
            getExcel(props.token, id, props.idiom.idiom).then(
                response => {
                    console.log(response.data)
                    let a = document.createElement('a')
                    a.href = response.data
                    a.click()
                },
                err => {
                    console.log(err)
                }
            )
    }


    return (
    <div className='quizzes-wrapper'>
        <h3 className='quizzes-title'>{props.idiom.quizzes.title}</h3>
        <Paper>
            <Table stickyHeader>
                <TableHead>
                    <TableRow className='quizzes-head-wrapper'>
                        <TableCell>{props.idiom.quizzes.name}</TableCell>
                        <TableCell>ID</TableCell>
                        <TableCell>{props.idiom.quizzes.questions}</TableCell>
                        <TableCell>{props.idiom.quizzes.download}</TableCell>
                        <TableCell>{props.idiom.quizzes.downloadDetail}</TableCell>
                    </TableRow>
                </TableHead>
                <TableBody>
                    {rows.map((q) => (
                        <TableRow className='quizzes-body-wrapper'>
                            <TableCell>{q.name}</TableCell>
                            <TableCell>{q.id}</TableCell>
                            <TableCell>{q.questions.length}</TableCell>
                            <TableCell>
                                    <GrDocumentPdf className='download-icon' onClick={() => getPdfResult(q.id, false)}/>
                                    <RiFileExcel2Line className='download-icon' onClick={() => getExcelResult(q.id)}/>
                            </TableCell>
                            <TableCell>
                                <GrDocumentPdf className='download-icon' onClick={() => getPdfResult(q.id, null)}/>
                            </TableCell>
                        </TableRow>
                    ))}
                </TableBody>
                <TableFooter>
                    <TableRow>
                        <TablePagination onChangePage={changePage} count={total}
                                         rowsPerPageOptions={[10, 20, 25]} rowsPerPage={nElements} page={page}
                                         labelRowsPerPage={props.idiom.quizzes.perPage}
                                         onChangeRowsPerPage={changePageSize} className='table-head-cells-wrapper'/>
                    </TableRow>
                </TableFooter>
            </Table>
        </Paper>
    </div>
);
}

export default connect(stateToProps, feedbackToProps)(Quizzes);
