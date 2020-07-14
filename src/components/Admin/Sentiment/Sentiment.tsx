import React, {CSSProperties, FC, useEffect, useState} from 'react';
import {dispatchToProps, StateProps, stateToProps} from "../../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import {BadSentiment, Sentiments} from "../../../http/httpTypes";
import {getSentiments, handle} from "../../../http/http";
import './Sentiment.css'
import {
    Button,
    Dialog, DialogActions,
    DialogContent,
    DialogTitle,
    Paper, Switch,
    Table,
    TableBody,
    TableCell, TableFooter,
    TableHead, TablePagination,
    TableRow, TextField
} from "@material-ui/core";
import {AiOutlineMail} from "react-icons/all";
import TablePaginationActions from "../../../utils/Utils";

interface IProps extends StateProps, RouteComponentProps<any> {
    display: boolean
}


const Sentiment: FC<IProps> = (props) => {

    const [sentiments, setSentiment] = useState<Sentiments[]>([])
    const [open, setOpen] = useState<boolean>(false)
    const [display, setDisplay] = useState<boolean>(props.display)
    const [cause, setCause] = useState<string>('')
    const [decision, setDecision] = useState<string>('')
    const [index, setIndex] = useState<number>(-1)
    const [page, setPage] = useState<number>(0)
    const [nElements, setNElements] = useState<number>(10)
    const [total, setTotal] = useState<number>(0)

    useEffect(() => {
        setDisplay(props.display)
    }, [props.display])

    useEffect(() => {
        if (props.token !== '' && display) {
            getSentiments(props.token, props.idiom.idiom, props.user, 0, 25).then(
                response => {
                    setSentiment(response.data.content)
                }
            )
        }
    }, [props.token, display])

    const avg = (sents: BadSentiment[]) => {
        let avg = 0
        sents.forEach((s) => avg += s.score)
        return (avg / sents.length).toFixed(3)
    }

    const openModal = (index: number) => {
        setOpen(true)
        setIndex(index)
    }

    const closeModal = () => {
        setOpen(false)
        setCause('')
        setDecision('')
        setIndex(-1)
    }

    const changeCause = (event: any) => {
        setCause(event.target.value)
    }

    const changeDecision = (event: any) => {
        setDecision(event.target.value)
    }

    const submit = () => {
        if(props.token !== '')
            handle(props.token, props.idiom.idiom, {banned: true, cause: cause, decision: decision, username: props.user}).then(
                response => {
                    closeModal()
                }
            )
    }

    const changePageSize = (event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        setNElements(parseInt(event.target.value, 10))
    }

    const changePage = (event: React.MouseEvent<HTMLButtonElement> | null, page: number) => {
        setPage(page)
    }

    return (
        <>
            <Paper className='sentiments-wrapper'>
                <Table stickyHeader>
                    <TableHead>
                        <TableRow className='sentiments-cells-wrapper'>
                            <TableCell>{props.idiom.sentiment.actions}</TableCell>
                            <TableCell>{props.idiom.sentiment.username}</TableCell>
                            <TableCell>{props.idiom.sentiment.id}</TableCell>
                            <TableCell>{props.idiom.sentiment.average}</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {sentiments.map((s, index) => (
                            <TableRow className='sentiments-cell-wrapper'>
                                <TableCell onClick={() => openModal(index)} style={{fontSize: '2vmax', cursor: 'pointer'}}>
                                    <AiOutlineMail/>
                                </TableCell>
                                <TableCell>{s.owner}</TableCell>
                                <TableCell>{s.id}</TableCell>
                                <TableCell>{avg(s.occurrences)}</TableCell>
                            </TableRow>
                        ))}
                    </TableBody>
                    <TableFooter>
                        <TableRow className='table-head-cells-wrapper'>
                            <TablePagination onChangePage={changePage} count={total} rowsPerPage={nElements} page={page}
                                             rowsPerPageOptions={[10, 20, 25]} onChangeRowsPerPage={changePageSize}
                                             labelRowsPerPage={props.idiom.allLogs.rowsPerPage} colSpan={7}
                                             ActionsComponent={TablePaginationActions}/>
                        </TableRow>
                    </TableFooter>
                </Table>
            </Paper>
            {sentiments.length !== 0 && index !== -1 && <Dialog open={open} onClose={closeModal} fullWidth>
                <DialogTitle>{props.idiom.sentiment.decide}</DialogTitle>
                <DialogContent>
                    <p>{props.idiom.sentiment.proof}</p>
                    {sentiments[index].occurrences?.map((o) => (
                        <div style={{marginLeft: '2vmax'}}>
                            <span>
                                <b>{props.idiom.header.date}</b>
                                {new Date(o.timestamp).toLocaleDateString()}
                                <b>{props.idiom.header.time}</b>
                                {new Date(o.timestamp).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})}
                            </span>
                            <span className='banned-p-style'>
                                <b>{props.idiom.header.said}</b>
                                {o.text}
                            </span>
                            <p/>
                        </div>
                    ))}
                    <p>{props.idiom.sentiment.text}</p>
                    <TextField style={{marginBottom: '2vh'}} label={props.idiom.sentiment.cause} fullWidth onChange={changeCause}/>
                    <TextField style={{marginBottom: '2vh'}} label={props.idiom.sentiment.decision} fullWidth onChange={changeDecision}/>
                </DialogContent>
                <DialogActions>
                    <Button style={{backgroundColor: 'red', color: 'white', outline: 'none'}} onClick={submit}>{props.idiom.sentiment.confirm}</Button>
                    <Button style={{backgroundColor: '#3e8e41', color: 'white', outline: 'none'}} onClick={closeModal}>{props.idiom.sentiment.cancel}</Button>
                </DialogActions>
            </Dialog>}
        </>
    )
}

export default connect(stateToProps, dispatchToProps)(Sentiment)
  